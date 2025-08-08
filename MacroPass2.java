import java.io.*;
import java.util.*;

public class MacroPass2 {

    static class MNTEntry {
        String name;
        int mdtIndex;
        MNTEntry(String name, int mdtIndex) {
            this.name = name;
            this.mdtIndex = mdtIndex;
        }
    }

    static Map<String, Integer> mnt = new HashMap<>();
    static List<String> mdt = new ArrayList<>();

    public static void main(String[] args) throws IOException {
        loadMNT("mnt.txt");
        loadMDT("mdt.txt");

        BufferedReader br = new BufferedReader(new FileReader("input.asm"));
        List<String> expandedCode = new ArrayList<>();
        String line;
        boolean inMacroDef = false;

        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (line.equalsIgnoreCase("macro")) {
                inMacroDef = true;
                continue;
            }
            if (line.equalsIgnoreCase("mend")) {
                inMacroDef = false;
                continue;
            }
            if (inMacroDef || line.isEmpty()) continue;

            String[] parts = line.split("[ ,]+");
            String macroName = parts[0];

            if (mnt.containsKey(macroName)) {
                String[] actualArgs = Arrays.copyOfRange(parts, 1, parts.length);
                expandMacro(macroName, actualArgs, expandedCode);
            } else {
                expandedCode.add(line);
            }
        }
        br.close();

        // Output final expanded code
        System.out.println("Pass 2 Expanded Assembly:\n");
        for (String codeLine : expandedCode) {
            System.out.println(codeLine);
        }
    }

    static void loadMNT(String filename) throws IOException {
        BufferedReader br = new BufferedReader(new FileReader(filename));
        String line;
        while ((line = br.readLine()) != null) {
            String[] parts = line.trim().split("\\s+");
            if (parts.length >= 2)
                mnt.put(parts[0], Integer.parseInt(parts[1]));
        }
        br.close();
    }

    static void loadMDT(String filename) throws IOException {
        BufferedReader br = new BufferedReader(new FileReader(filename));
        String line;
        while ((line = br.readLine()) != null) {
            mdt.add(line.trim());
        }
        br.close();
    }

    static void expandMacro(String macroName, String[] actualArgs, List<String> output) {
        int index = mnt.get(macroName);
        String defLine = mdt.get(index);
        String[] formalArgs = defLine.substring(defLine.indexOf(' ') + 1).split(",");

        Map<String, String> argMap = new HashMap<>();
        for (int i = 0; i < formalArgs.length; i++) {
            if (i < actualArgs.length)
                argMap.put("#" + (i + 1), actualArgs[i]);
        }

        for (int i = index + 1; i < mdt.size(); i++) {
            String line = mdt.get(i);
            if (line.equalsIgnoreCase("MEND")) break;

            // Nested macro expansion
            String[] tokens = line.split("[ ,]+");
            if (mnt.containsKey(tokens[0])) {
                String[] nestedArgs = new String[tokens.length - 1];
                for (int j = 1; j < tokens.length; j++) {
                    String val = argMap.getOrDefault(tokens[j], tokens[j]);
                    nestedArgs[j - 1] = val;
                }
                expandMacro(tokens[0], nestedArgs, output);
            } else {
                // Replace # with actual
                for (Map.Entry<String, String> e : argMap.entrySet()) {
                    line = line.replace(e.getKey(), e.getValue());
                }
                output.add(line);
            }
        }
    }
}
