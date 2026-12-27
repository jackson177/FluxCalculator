import com.flux.calc.NumberGroups;
import com.flux.calc.MathEngine;

public class GroupingAudit {
    static void check(String input, String expected) {
        String actual = NumberGroups.display(input);
        if (!expected.equals(actual)) throw new AssertionError(input + " -> " + actual);
    }
    public static void main(String[] args) {
        check("999", "999");
        check("1000", "1,000");
        check("-1234567.89000", "-1,234,567.89000");
        check("12345.67×(1000+0.1234567)", "12,345.67×(1,000+0.1234567)");
        check(".123456+1234.", ".123456+1,234.");
        check("1.234567E-1000", "1.234567E-1000");
        check("12345678901234567890", "12,345,678,901,234,567,890");
        check(MathEngine.result("999999+1",true),"1,000,000");
        System.out.println("Number grouping passed");
    }
}
