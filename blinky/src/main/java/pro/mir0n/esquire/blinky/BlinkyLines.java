/*
 *  Esquire frameworks (tm)
 *  blinky -- the blinkyPostern client
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 11/27/2026 mir0n  v2.0.4 -- created: one input line as a command -- a JSON command or a money verb (deposit,
 *                   withdrawal, transfer) with the amount typed positive; null for a blank or # line
 * 11/29/2026 mir0n  v2.0.4 -- the frame types from blinky.dto
 */

package pro.mir0n.esquire.blinky;

import pro.mir0n.esquire.blinky.dto.BlinkyCommand;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * One line of the command line, as a command. A line is either a JSON command
 * ({@code {"op":"esq-acct","kind":52,"id":"11","fields":{...}}}) or a money verb:
 * <pre>
 *   deposit    &lt;kind&gt; &lt;id&gt; &lt;amount&gt; [name=value ...]
 *   withdrawal &lt;kind&gt; &lt;id&gt; &lt;amount&gt; [name=value ...]
 *   transfer   &lt;kind&gt; &lt;id&gt; &lt;amount&gt; id2=&lt;account&gt; kind2=&lt;kind&gt; [rate=&lt;rate&gt;] [name=value ...]
 * </pre>
 * The amount is typed positive, as in the explorer's dialogs; a withdrawal and a transfer send it negative.
 * A blank line and a line starting with # are not commands: {@link #commandOf} returns null for them.
 */
public class BlinkyLines {

    public static final int TYPE_DEPOSIT = 1;
    public static final int TYPE_WITHDRAWAL = 2;
    public static final int TYPE_TRANSFER = 3;

    private final ObjectMapper mapper = new ObjectMapper();

    @SuppressWarnings("unchecked")
    public BlinkyCommand commandOf(String line) {
        BlinkyCommand ret = null;
        String text = line.trim();
        if (!text.isEmpty() && !text.startsWith("#")) {
            if (text.startsWith("{")) {
                Map<String, Object> json;
                try {
                    json = mapper.readValue(text, Map.class);
                } catch (Exception e) {
                    throw new BlinkyException("not a JSON command: " + text, e);
                }
                ret = jsonCommand(json, text);
            } else {
                ret = verbCommand(text.split("\\s+"));
            }
        }
        return ret;
    }

    @SuppressWarnings("unchecked")
    private static BlinkyCommand jsonCommand(Map<String, Object> json, String text) {
        Object op = json.get(BlinkyFrames.OP);
        Object kind = json.get(BlinkyFrames.KIND);
        Object id = json.get(BlinkyFrames.ID);
        Object fields = json.get(BlinkyFrames.FIELDS);
        if (!(kind instanceof Number) || id == null) {
            throw new BlinkyException("a JSON command needs a numeric kind and an id: " + text);
        }
        String opText = BlinkyCommand.OP_ACCT;
        if (op != null) {
            opText = String.valueOf(op);
        }
        Map<String, Object> fieldMap = Map.of();
        if (fields instanceof Map) {
            fieldMap = (Map<String, Object>) fields;
        }
        Object cmd = json.get(BlinkyFrames.CMD);
        String cmdText = null;
        if (cmd != null) {
            cmdText = String.valueOf(cmd);
        }
        return new BlinkyCommand(opText, ((Number) kind).intValue(), String.valueOf(id), cmdText, fieldMap);
    }

    private static BlinkyCommand verbCommand(String[] words) {
        if (words.length < 4) {
            throw new BlinkyException("a command needs: <verb> <kind> <id> <amount>: " + String.join(" ", words));
        }
        int type;
        boolean negative;
        switch (words[0].toLowerCase()) {
        case "deposit":
            type = TYPE_DEPOSIT;
            negative = false;
            break;
        case "withdrawal":
            type = TYPE_WITHDRAWAL;
            negative = true;
            break;
        case "transfer":
            type = TYPE_TRANSFER;
            negative = true;
            break;
        default:
            throw new BlinkyException("not a money verb (deposit, withdrawal, transfer): " + words[0]);
        }
        int kind;
        BigDecimal amount;
        try {
            kind = Integer.parseInt(words[1]);
            amount = new BigDecimal(words[3]);
        } catch (NumberFormatException e) {
            throw new BlinkyException("kind must be a whole number and amount a number: " + words[1] + " "
                    + words[3], e);
        }
        if (amount.signum() <= 0) {
            throw new BlinkyException("type the amount positive: " + words[3]);
        }
        if (negative) {
            amount = amount.negate();
        }
        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put("typeId", type);
        fields.put("amount", amount);
        for (int i = 4; i < words.length; i++) {
            int eq = words[i].indexOf('=');
            if (eq <= 0) {
                throw new BlinkyException("a field is name=value: " + words[i]);
            }
            fields.put(words[i].substring(0, eq), words[i].substring(eq + 1));
        }
        if (type == TYPE_TRANSFER && (!fields.containsKey("id2") || !fields.containsKey("kind2"))) {
            throw new BlinkyException("a transfer needs id2=<account> and kind2=<kind>");
        }
        return BlinkyCommand.money(kind, words[2], fields);
    }
}
