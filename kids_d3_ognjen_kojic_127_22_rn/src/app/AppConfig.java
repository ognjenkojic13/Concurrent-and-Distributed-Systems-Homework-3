package app;

import mutex.SimpleMutex;
import mutex.SuzukiKasamiMutex;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Properties;
import java.util.stream.Collectors;

/**
 * This class contains all the global application configuration stuff.
 */
public class AppConfig {

	public static ServentInfo myServentInfo;
	public static SimpleMutex simpleMutex;
	public static boolean INITIALIZED = false;
	public static int BOOTSTRAP_PORT;
	public static int SERVENT_COUNT;

	public static ChordState chordState;

	public static void timestampedStandardPrint(String message) {
		DateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");
		Date now = new Date();
		System.out.println(timeFormat.format(now) + " - " + message);
	}

	public static void timestampedErrorPrint(String message) {
		DateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");
		Date now = new Date();
		System.err.println(timeFormat.format(now) + " - " + message);
	}

	public static void readConfig(String configName, int serventId){
		Properties properties = new Properties();
		try {
			properties.load(new FileInputStream(new File(configName)));
		} catch (IOException e) {
			timestampedErrorPrint("Couldn't open properties file. Exiting...");
			System.exit(0);
		}

		try {
			BOOTSTRAP_PORT = Integer.parseInt(properties.getProperty("bs.port"));
		} catch (NumberFormatException e) {
			timestampedErrorPrint("Problem reading bootstrap_port. Exiting...");
			System.exit(0);
		}

		try {
			SERVENT_COUNT = Integer.parseInt(properties.getProperty("servent_count"));
		} catch (NumberFormatException e) {
			timestampedErrorPrint("Problem reading servent_count. Exiting...");
			System.exit(0);
		}

		try {
			int chordSize = Integer.parseInt(properties.getProperty("chord_size"));
			ChordState.CHORD_SIZE = chordSize;
			chordState = new ChordState();
		} catch (NumberFormatException e) {
			timestampedErrorPrint("Problem reading chord_size. Must be a number that is a power of 2. Exiting...");
			System.exit(0);
		}

		String portProperty = "servent" + serventId + ".port";

		int serventPort = -1;
		try {
			serventPort = Integer.parseInt(properties.getProperty(portProperty));
		} catch (NumberFormatException e) {
			timestampedErrorPrint("Problem reading " + portProperty + ". Exiting...");
			System.exit(0);
		}

		myServentInfo = new ServentInfo("localhost", serventPort);
	}

	public static int getPortForChordId(int chordId) {
		for (ServentInfo info : chordState.getAllNodeInfo()) {
			if (info.getChordId() == chordId) {
				return info.getListenerPort();
			}
		}
		return -1;
	}

	public static List<ServentInfo> getAllNodeInfo() {
		return chordState.getAllNodeInfo();
	}
	List<Integer> allPorts = AppConfig.getAllNodeInfo()
			.stream()
			.map(ServentInfo::getListenerPort)
			.collect(Collectors.toList());
}