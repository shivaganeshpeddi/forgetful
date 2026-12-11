import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
import java.util.StringTokenizer;

public class ForgetfulPrinter {

    static class Entry {
        char ch;
        boolean isProtected;

        Entry(char ch, boolean isProtected) {
            this.ch = ch;
            this.isProtected = isProtected;
        }
    }

    static class Operation {
        int type;
        List<Integer> deletedIndices = new ArrayList<>();
        List<Entry> deletedEntries = new ArrayList<>();
        int toggledIndex = -1;
        int prevSegmentStart = 0;

        Operation(int type, int prevSegmentStart) {
            this.type = type;
            this.prevSegmentStart = prevSegmentStart;
        }
    }

    public static void main(String[] args) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        String firstLine = br.readLine();
        if (firstLine == null || firstLine.trim().isEmpty()) {
            return;
        }

        int n = Integer.parseInt(firstLine.trim());
        List<Entry> tape = new ArrayList<>();
        Stack<Operation> undoStack = new Stack<>();
        int segmentStart = 0;

        for (int i = 0; i < n; i++) {
            String line = br.readLine();
            if (line == null) break;
            StringTokenizer st = new StringTokenizer(line);
            if (!st.hasMoreTokens()) continue;

            String cmd = st.nextToken();

            if (cmd.equals("PRINT")) {
                char c = st.nextToken().charAt(0);

                if (c >= 'a' && c <= 'z') {
                    Operation op = new Operation(1, segmentStart);
                    tape.add(new Entry(c, false));
                    undoStack.push(op);

                } else if (c == '#') {
                    Operation op = new Operation(1, segmentStart);
                    tape.add(new Entry('#', false));
                    segmentStart = tape.size();
                    undoStack.push(op);

                } else if (c >= 'A' && c <= 'Z') {
                    Operation op = new Operation(3, segmentStart);
                    int delIdx = findRightmostUnprotected(tape, segmentStart);
                    if (delIdx != -1) {
                        op.deletedIndices.add(delIdx);
                        op.deletedEntries.add(tape.remove(delIdx));
                    }
                    tape.add(new Entry(c, false));
                    undoStack.push(op);

                } else if (c == '~') {
                    handleDelete(tape, segmentStart, 1, undoStack);
                }

            } else if (cmd.equals("BACKSPACE")) {
                handleDelete(tape, segmentStart, 1, undoStack);

            } else if (cmd.equals("ERASE")) {
                int k = Integer.parseInt(st.nextToken());
                handleDelete(tape, segmentStart, k, undoStack);

            } else if (cmd.equals("LOCK")) {
                if (tape.size() > segmentStart) {
                    int targetIdx = tape.size() - 1;
                    Entry target = tape.get(targetIdx);
                    target.isProtected = !target.isProtected;

                    Operation op = new Operation(4, segmentStart);
                    op.toggledIndex = targetIdx;
                    undoStack.push(op);
                }

            } else if (cmd.equals("UNDO")) {
                if (!undoStack.isEmpty()) {
                    Operation op = undoStack.pop();
                    segmentStart = op.prevSegmentStart;

                    if (op.type == 1) {
                        tape.remove(tape.size() - 1);

                    } else if (op.type == 2) {
                        for (int j = op.deletedIndices.size() - 1; j >= 0; j--) {
                            tape.add(op.deletedIndices.get(j), op.deletedEntries.get(j));
                        }

                    } else if (op.type == 3) {
                        tape.remove(tape.size() - 1);
                        if (!op.deletedIndices.isEmpty()) {
                            tape.add(op.deletedIndices.get(0), op.deletedEntries.get(0));
                        }

                    } else if (op.type == 4) {
                        Entry target = tape.get(op.toggledIndex);
                        target.isProtected = !target.isProtected;
                    }
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        for (Entry e : tape) {
            if (e.ch != '#') {
                sb.append(e.ch);
            }
        }
        System.out.println(sb.toString());
    }

    private static int findRightmostUnprotected(List<Entry> tape, int segmentStart) {
        for (int i = tape.size() - 1; i >= segmentStart; i--) {
            if (!tape.get(i).isProtected) {
                return i;
            }
        }
        return -1;
    }

    private static void handleDelete(List<Entry> tape, int segmentStart, int k, Stack<Operation> undoStack) {
        Operation op = new Operation(2, segmentStart);
        int count = 0;

        for (int i = tape.size() - 1; i >= segmentStart && count < k; i--) {
            if (!tape.get(i).isProtected) {
                op.deletedIndices.add(i);
                op.deletedEntries.add(tape.remove(i));
                count++;
            }
        }

        if (count > 0) {
            undoStack.push(op);
        }
    }
}
