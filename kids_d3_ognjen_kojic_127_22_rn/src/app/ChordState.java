package app;

import servent.message.AskGetMessage;
import servent.message.PutMessage;
import servent.message.WelcomeMessage;
import servent.message.util.MessageUtil;
import mutex.SimpleMutex;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ChordState {

	public static int CHORD_SIZE;

	public static int chordHash(int value) {
		return 61 * value % CHORD_SIZE;
	}

	private int chordLevel;
	private ServentInfo[] successorTable;
	private ServentInfo predecessorInfo;

	private final List<ServentInfo> allNodeInfo = new ArrayList<>();

	private Map<Integer, Integer> valueMap;
	private Map<Integer, Boolean> visibilityMap = new ConcurrentHashMap<>();

	private Set<Integer> pendingFollowRequests = new HashSet<>();

	private final SimpleMutex mutex = new SimpleMutex();

	public ChordState() {
		this.chordLevel = 1;
		int tmp = CHORD_SIZE;
		while (tmp != 2) {
			if (tmp % 2 != 0) throw new NumberFormatException();
			tmp /= 2;
			this.chordLevel++;
		}
		successorTable = new ServentInfo[chordLevel];
		predecessorInfo = null;
		valueMap = new HashMap<>();
		visibilityMap = new ConcurrentHashMap<>();
		successorTable[0] = AppConfig.myServentInfo;
		AppConfig.timestampedStandardPrint("ChordState initialized with chordLevel = " + chordLevel);
	}

	public void init(WelcomeMessage welcomeMsg) {
		successorTable[0] = new ServentInfo("localhost", welcomeMsg.getSenderPort());
		this.valueMap = welcomeMsg.getValues();
		AppConfig.timestampedStandardPrint("WelcomeMessage received: successor set to port " + welcomeMsg.getSenderPort());
		try (Socket bsSocket = new Socket("localhost", AppConfig.BOOTSTRAP_PORT)) {
			PrintWriter bsWriter = new PrintWriter(bsSocket.getOutputStream());
			bsWriter.write("New\n" + AppConfig.myServentInfo.getListenerPort() + "\n");
			bsWriter.flush();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	public int getChordLevel() { return chordLevel; }
	public ServentInfo[] getSuccessorTable() { return successorTable; }
	public int getNextNodePort() { return successorTable[0].getListenerPort(); }
	public ServentInfo getPredecessor() { return predecessorInfo; }
	public void setPredecessor(ServentInfo newNodeInfo) {
		predecessorInfo = newNodeInfo;
		AppConfig.timestampedStandardPrint("Predecessor set to port " + (newNodeInfo == null ? "null" : newNodeInfo.getListenerPort()));
	}
	public Map<Integer, Integer> getValueMap() { return valueMap; }
	public void setValueMap(Map<Integer, Integer> valueMap) {
		this.valueMap = valueMap;
		AppConfig.timestampedStandardPrint("Value map updated with " + valueMap.size() + " entries.");
	}
	public Map<Integer, Boolean> getVisibilityMap() { return visibilityMap; }
	public boolean isPublic(int key) { return visibilityMap.getOrDefault(key, false); }

	public void removeNeighbor(int port) {
		if (port == AppConfig.myServentInfo.getListenerPort()) {
			AppConfig.timestampedErrorPrint("Cannot remove self from ChordState.");
			return;
		}
		AppConfig.timestampedStandardPrint("Removing port " + port + " from ChordState...");

		try {
			AppConfig.timestampedStandardPrint("Trying to acquire mutex lock for removeNeighbor...");
			mutex.lockBlocking();
			AppConfig.timestampedStandardPrint("Mutex lock acquired for removeNeighbor.");

			AppConfig.timestampedStandardPrint("Pre-removal allNodeInfo: " +
					allNodeInfo.stream().map(ServentInfo::getListenerPort).toList());

			allNodeInfo.removeIf(info -> info.getListenerPort() == port);

			if (allNodeInfo.isEmpty()) {
				AppConfig.timestampedErrorPrint("allNodeInfo is empty after removing port " + port + ". Adding self as fallback...");
				allNodeInfo.add(AppConfig.myServentInfo);
				for (ServentInfo s : successorTable) {
					if (s != null && s.getListenerPort() != AppConfig.myServentInfo.getListenerPort()) {
						if (!allNodeInfo.contains(s)) {
							allNodeInfo.add(s);
							AppConfig.timestampedStandardPrint("Fallback succeeded: Added successor port " + s.getListenerPort() + " to allNodeInfo");
						}
					}
				}
			}

			AppConfig.timestampedStandardPrint("Post-removal allNodeInfo: " +
					allNodeInfo.stream().map(ServentInfo::getListenerPort).toList());

		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		} finally {
			mutex.unlock();
			AppConfig.timestampedStandardPrint("Mutex lock released for removeNeighbor.");
		}

		boolean hasNonNull = false;
		for (ServentInfo s : successorTable) {
			if (s != null) {
				hasNonNull = true;
				break;
			}
		}
		if (!hasNonNull) {
			successorTable[0] = AppConfig.myServentInfo;
			for (int i = 1; i < successorTable.length; i++) {
				successorTable[i] = null;
			}
			AppConfig.timestampedStandardPrint("SuccessorTable was empty, reset to self.");
		}

		updateSuccessorTable();
		AppConfig.timestampedStandardPrint("Updated state after removal of port " + port);
	}

	public boolean isKeyMine(int key) {
		if (predecessorInfo == null) {
			AppConfig.timestampedStandardPrint("Predecessor is null, assuming key " + key + " is mine.");
			return true;
		}
		int predId = predecessorInfo.getChordId();
		int myId = AppConfig.myServentInfo.getChordId();
		boolean mine = (predId < myId) ? key <= myId && key > predId : key <= myId || key > predId;
		AppConfig.timestampedStandardPrint("Key " + key + " ownership: " + (mine ? "MINE" : "NOT mine"));
		return mine;
	}

	public ServentInfo getNextNodeForKey(int key) {
		if (isKeyMine(key)) return AppConfig.myServentInfo;

		try {
			AppConfig.timestampedStandardPrint("Trying to acquire mutex lock for getNextNodeForKey...");
			mutex.lockBlocking();
			AppConfig.timestampedStandardPrint("Mutex lock acquired for getNextNodeForKey.");

			if (allNodeInfo.isEmpty()) {
				AppConfig.timestampedErrorPrint("allNodeInfo is empty. Network is partitioned or node isolated. Cannot route key " + key);
				return null;
			}
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			return null;
		} finally {
			mutex.unlock();
			AppConfig.timestampedStandardPrint("Mutex lock released for getNextNodeForKey.");
		}

		if (successorTable[0] == null) {
			AppConfig.timestampedErrorPrint("Cannot find port for chordId=" + key + " – skipping request.");
			return null;
		}

		int startInd = 0;
		if (key < AppConfig.myServentInfo.getChordId()) {
			int skip = 1;
			while (successorTable.length > skip &&
					successorTable[skip] != null &&
					successorTable[skip].getChordId() > successorTable[startInd].getChordId()) {
				startInd++;
				skip++;
			}
		}

		int previousId = successorTable[startInd].getChordId();
		for (int i = startInd + 1; i < successorTable.length; i++) {
			if (successorTable[i] == null) break;
			int successorId = successorTable[i].getChordId();
			if (successorId >= key || (key > previousId && successorId < previousId)) {
				AppConfig.timestampedStandardPrint("Next node for key " + key + " is " + successorTable[i - 1].getListenerPort());
				return successorTable[i - 1];
			}
			previousId = successorId;
		}
		AppConfig.timestampedStandardPrint("Fallback to first successor: " + successorTable[0].getListenerPort());
		return successorTable[0];
	}

	public int getValue(int key) {
		if (isKeyMine(key)) return valueMap.getOrDefault(key, -1);
		ServentInfo nextNode = getNextNodeForKey(key);
		if (nextNode == null) {
			AppConfig.timestampedErrorPrint("No next node found for key " + key + ". Cannot forward request.");
			return -2;
		}
		MessageUtil.sendMessage(new AskGetMessage(AppConfig.myServentInfo.getListenerPort(), nextNode.getListenerPort(), key, ""));
		return -2;
	}

	public void putValue(int key, int value) {
		if (isKeyMine(key)) {
			valueMap.put(key, value);
			AppConfig.timestampedStandardPrint("Stored value locally: Key = " + key + ", Value = " + value);
		} else {
			ServentInfo nextNode = getNextNodeForKey(key);
			AppConfig.timestampedStandardPrint("Forwarding putValue for key " + key + " to port " + nextNode.getListenerPort());
			MessageUtil.sendMessage(new PutMessage(AppConfig.myServentInfo.getListenerPort(), nextNode.getListenerPort(), key, value));
		}
	}

	public void putValue(int key, int value, boolean isPublic) {
		valueMap.put(key, value);
		visibilityMap.put(key, isPublic);
		AppConfig.timestampedStandardPrint("Stored in DHT: Key = " + key + " | Value = " + value + " | Visibility = " + (isPublic ? "PUBLIC" : "PRIVATE"));
	}

	public void removeValue(int key) {
		valueMap.remove(key);
		visibilityMap.remove(key);
		AppConfig.timestampedStandardPrint("Removed from DHT: Key = " + key);
	}

	public void removeVisibility(int key) {
		visibilityMap.remove(key);
	}

	public boolean isFilePublic(int key) {
		return visibilityMap.getOrDefault(key, false);
	}

	public List<ServentInfo> getAllNodeInfo() {
		try {
			AppConfig.timestampedStandardPrint("Trying to acquire mutex lock for getAllNodeInfo...");
			mutex.lockBlocking();
			AppConfig.timestampedStandardPrint("Mutex lock acquired for getAllNodeInfo.");
			return new ArrayList<>(allNodeInfo);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			return Collections.emptyList();
		} finally {
			mutex.unlock();
			AppConfig.timestampedStandardPrint("Mutex lock released for getAllNodeInfo.");
		}
	}

	public ServentInfo getFirstAliveSuccessor(Set<Integer> failedPorts) {
		try {
			AppConfig.timestampedStandardPrint("Trying to acquire mutex lock for getFirstAliveSuccessor...");
			mutex.lockBlocking();
			AppConfig.timestampedStandardPrint("Mutex lock acquired for getFirstAliveSuccessor.");

			for (ServentInfo node : allNodeInfo) {
				if (node.getListenerPort() != AppConfig.myServentInfo.getListenerPort()
						&& !failedPorts.contains(node.getListenerPort())) {
					AppConfig.timestampedStandardPrint("First alive successor found: " + node.getListenerPort());
					return node;
				}
			}
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			return null;
		} finally {
			mutex.unlock();
			AppConfig.timestampedStandardPrint("Mutex lock released for getFirstAliveSuccessor.");
		}
		AppConfig.timestampedErrorPrint(" No alive successor found.");
		return null;
	}

	public void addNodes(List<ServentInfo> newNodes) {
		try {
			AppConfig.timestampedStandardPrint("Trying to acquire mutex lock for addNodes...");
			mutex.lockBlocking();
			AppConfig.timestampedStandardPrint("Mutex lock acquired for addNodes.");

			for (ServentInfo info : newNodes) {
				boolean alreadyExists = allNodeInfo.stream()
						.anyMatch(existing -> existing.getListenerPort() == info.getListenerPort());
				if (!alreadyExists && info.getListenerPort() != AppConfig.myServentInfo.getListenerPort()) {
					AppConfig.timestampedStandardPrint("Adding node: " + info.getListenerPort());
					allNodeInfo.add(info);
				} else if (info.getListenerPort() == AppConfig.myServentInfo.getListenerPort()) {
					AppConfig.timestampedStandardPrint("Ignoring self in node list: " + info.getListenerPort());
				} else {
					AppConfig.timestampedStandardPrint("Node " + info.getListenerPort() + " already exists in allNodeInfo.");
				}
			}

			allNodeInfo.sort(Comparator.comparingInt(ServentInfo::getChordId));

			List<ServentInfo> before = new ArrayList<>();
			List<ServentInfo> after = new ArrayList<>();
			int myId = AppConfig.myServentInfo.getChordId();

			for (ServentInfo info : allNodeInfo) {
				if (info.getChordId() < myId) before.add(info);
				else after.add(info);
			}

			List<ServentInfo> newSorted = new ArrayList<>();
			newSorted.addAll(after);
			newSorted.addAll(before);

			if (newSorted.size() >= allNodeInfo.size()) {
				allNodeInfo.clear();
				allNodeInfo.addAll(newSorted);
			}

			if (!before.isEmpty() || !after.isEmpty()) {
				predecessorInfo = !before.isEmpty() ? before.get(before.size() - 1) : after.get(after.size() - 1);
				AppConfig.timestampedStandardPrint("New predecessor: " + predecessorInfo.getListenerPort());
			} else {
				AppConfig.timestampedStandardPrint("Predecessor remains unchanged.");
			}

			updateSuccessorTable();
			AppConfig.timestampedStandardPrint("addNodes: added " + newNodes.size() + ", total: " + allNodeInfo.size());

			AppConfig.timestampedStandardPrint("allNodeInfo: " + allNodeInfo.stream().map(ServentInfo::getListenerPort).toList());
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		} finally {
			mutex.unlock();
			AppConfig.timestampedStandardPrint("Mutex lock released for addNodes.");
		}
	}

	private void updateSuccessorTable() {
		try {
			AppConfig.timestampedStandardPrint("Trying to acquire mutex lock for updateSuccessorTable...");
			mutex.lockBlocking();
			AppConfig.timestampedStandardPrint("Mutex lock acquired for updateSuccessorTable.");

			if (allNodeInfo.isEmpty()) {
				AppConfig.timestampedErrorPrint("updateSuccessorTable: allNodeInfo is empty!");
				return;
			}
			AppConfig.timestampedStandardPrint("Updating successor table...");

			int currentIndex = 0;
			ServentInfo current = allNodeInfo.get(currentIndex);
			successorTable[0] = current;

			int currentIncrement = 2;
			ServentInfo previousNode = AppConfig.myServentInfo;

			for (int i = 1; i < chordLevel; i++, currentIncrement *= 2) {
				int currentValue = (AppConfig.myServentInfo.getChordId() + currentIncrement) % CHORD_SIZE;
				int currentId = current.getChordId();
				int previousId = previousNode.getChordId();

				while (true) {
					if (currentValue > currentId) {
						if (currentId > previousId || currentValue < previousId) {
							previousId = currentId;
							currentIndex = (currentIndex + 1) % allNodeInfo.size();
							current = allNodeInfo.get(currentIndex);
							currentId = current.getChordId();
						} else {
							successorTable[i] = current;
							break;
						}
					} else {
						ServentInfo nextNode = allNodeInfo.get((currentIndex + 1) % allNodeInfo.size());
						int nextNodeId = nextNode.getChordId();
						if (nextNodeId < currentId && currentValue <= nextNodeId) {
							previousId = currentId;
							currentIndex = (currentIndex + 1) % allNodeInfo.size();
							current = allNodeInfo.get(currentIndex);
							currentId = current.getChordId();
						} else {
							successorTable[i] = current;
							break;
						}
					}
				}
				AppConfig.timestampedStandardPrint("Successor[" + i + "] = " + successorTable[i].getListenerPort());
			}
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		} finally {
			mutex.unlock();
			AppConfig.timestampedStandardPrint("🔐 Mutex lock released for updateSuccessorTable.");
		}
	}



	public void addPendingFollowRequest(int port) {
		pendingFollowRequests.add(port);
		AppConfig.timestampedStandardPrint("Added pending follow request from port: " + port);
	}

	public void removePendingFollowRequest(int port) {
		pendingFollowRequests.remove(port);
		AppConfig.timestampedStandardPrint("Removed pending follow request from port: " + port);
	}

	public boolean isCollision(int chordId) {
		if (chordId == AppConfig.myServentInfo.getChordId()) {
			return true;
		}
		try {
			AppConfig.timestampedStandardPrint("Trying to acquire mutex lock for isCollision...");
			mutex.lockBlocking();
			AppConfig.timestampedStandardPrint("Mutex lock acquired for isCollision.");

			for (ServentInfo serventInfo : allNodeInfo) {
				if (serventInfo.getChordId() == chordId) {
					return true;
				}
			}
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			return false;
		} finally {
			mutex.unlock();
			AppConfig.timestampedStandardPrint("Mutex lock released for isCollision.");
		}
		return false;
	}
	public ServentInfo getBuddyForPort(int port) {
		AppConfig.timestampedStandardPrint("Buddy lookup for suspected port: " + port);

		synchronized (allNodeInfo) {
			for (ServentInfo node : successorTable) {
				if (node != null) {
					AppConfig.timestampedStandardPrint("Checking successorTable node: " + node.getListenerPort());
					if (node.getListenerPort() != port && node.getListenerPort() != AppConfig.myServentInfo.getListenerPort()) {
						AppConfig.timestampedStandardPrint("Buddy selected from successorTable: " + node.getListenerPort());
						return node;
					}
				}
			}

			// fallback na allNodeInfo ako nema u successor table
			for (ServentInfo node : allNodeInfo) {
				if (node.getListenerPort() != port && node.getListenerPort() != AppConfig.myServentInfo.getListenerPort()) {
					AppConfig.timestampedStandardPrint("Buddy selected from allNodeInfo: " + node.getListenerPort());
					return node;
				} else {
					AppConfig.timestampedStandardPrint("Skipping node in allNodeInfo: " + node.getListenerPort());
				}
			}
		}

		AppConfig.timestampedErrorPrint("No buddy found for suspected port: " + port);
		return null;
	}

}