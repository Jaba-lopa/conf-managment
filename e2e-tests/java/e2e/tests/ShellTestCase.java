package e2e.tests;

import java.io.PrintWriter;

public class ShellTestCase {

    private final String caseName;
    private final String input;
    private final String exceptedOutput;

    public ShellTestCase(String caseName, String input, String exceptedOutput) {
        this.caseName = caseName;
        this.input = input;
        this.exceptedOutput = exceptedOutput == null ? null : exceptedOutput.replaceAll(" ", "⎵");
    }

    public String getCaseName() {
        return caseName;
    }

    public String getCaseInput() {
        return input;
    }

    public String getCaseExceptedOutput() {
        return exceptedOutput;
    }

    public void runTest(PrintWriter writer) {
        if (input != null && !input.equals("")) {
            writer.println(input);
        }
    }
};
