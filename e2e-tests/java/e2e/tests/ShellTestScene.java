package e2e.tests;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class ShellTestScene {

    private final String name;
    private final List<ShellTestCase> testCases;
    private final List<String> commandToProcessBuilder;

    private final String GREEN = "\u001B[32m";
    private final String RED = "\u001B[31m";
    private final String YELLOW = "\u001B[33m";
    private final String BOLD = "\u001b[1m";
    private final String RESET = "\u001B[0m";

    public ShellTestScene(String name, List<String> commandToProcessBuilder, List<ShellTestCase> testCases) {
        this.name = name;
        this.commandToProcessBuilder = commandToProcessBuilder;
        this.testCases = testCases;
    }

    public boolean run() {
        try {
            System.out.println(YELLOW + "RUN SCENE" + RESET + " " + name);
            ProcessBuilder pb = new ProcessBuilder(commandToProcessBuilder);
            pb.redirectErrorStream(true);

            Process process = pb.start();

            PrintWriter writer = new PrintWriter(
                    new OutputStreamWriter(process.getOutputStream(), StandardCharsets.UTF_8), true);
            executeTestCases(writer);
            writer.close();

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8));
            List<String> results = readerTestCases(reader);
            reader.close();

            reviewTestResults(results);
            return true;

        } catch (Exception e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    private void executeTestCases(PrintWriter writer) {
        for (ShellTestCase testCase : testCases) {
            testCase.runTest(writer);
        }
    }

    private List<String> readerTestCases(BufferedReader reader) throws IOException {
        String line;
        StringBuilder buffer = new StringBuilder();
        List<String> results = new ArrayList<>();

        while ((line = reader.readLine()) != null) {
            int i = line.lastIndexOf(":~$ ");

            line = (i == -1) ? line : line.substring(i + 4);

            if (i == -1) {
                buffer.append(line).append("\n");
            } else {

                if (buffer.isEmpty()) {
                    buffer.append(line).append("\n");

                } else {
                    String result = buffer.toString().substring(0, buffer.length() - 1).replaceAll(" ", "⎵");
                    buffer.setLength(0);
                    buffer.append(line).append("\n");

                    results.add(result);
                }
            }
        }

        return results;
    }

    private void reviewTestResults(List<String> results) {
        int resultNum = 0;
        int passedCount = 0;

        for (ShellTestCase testCase : testCases) {
            System.out.println("TEST: " + testCase.getCaseName());

            if (testCase.getCaseExceptedOutput() == null) {
                System.out.println(GREEN + "✅ Command execute (no output excepted)" + RESET);
                System.out.println();
                passedCount++;
                continue;
            }

            boolean passed = testCase.getCaseExceptedOutput().equals(results.get(resultNum));

            if (passed) {
                System.out.println(GREEN + "✅ PASSED" + RESET);
                passedCount++;

            } else {
                System.out.println(RED + "❌ FAILED" + RESET);
                System.out.println("Excepted: [");
                System.out.println(testCase.getCaseExceptedOutput() + "]");
                System.out.println("Actual: [");
                System.out.println(results.get(resultNum) + "]");
            }
            resultNum++;
            System.out.println();
        }
        System.out.println(BOLD + "---RESULT:" + RESET + " " + passedCount + "/" + testCases.size() + " tests passed---\n");
    }
};
