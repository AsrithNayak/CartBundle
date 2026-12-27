import java.util.Scanner;

/** Interactive demo that prints every pointer movement. */
public class Main {
    public static void main(String[] args) {
        Matcher.Product[] items = Matcher.sort(new Matcher.Product[] {
            new Matcher.Product("Phone Case", 100), new Matcher.Product("USB Cable", 200),
            new Matcher.Product("Mouse", 300), new Matcher.Product("Power Bank", 400),
            new Matcher.Product("Earbuds", 600), new Matcher.Product("Keyboard", 800)});
        System.out.println("CartBundle - products:");
        for (var p : items) System.out.printf("  %-12s Rs %d%n", p.id(), p.price());
        System.out.print("\nVoucher target amount (Rs): ");
        var in = new Scanner(System.in);
        if (!in.hasNextInt()) {
            System.out.println("Please enter a whole number.");
            return;
        }
        int target = in.nextInt();
        int left = 0, right = items.length - 1;
        while (left < right) {
            var a = items[left];
            var b = items[right];
            int sum = a.price() + b.price();
            System.out.printf("  %d + %d = %d", a.price(), b.price(), sum);
            if (sum == target) {
                System.out.printf("  -> match!%n%nAdd %s and %s to unlock your voucher.%n", a.id(), b.id());
                return;
            }
            if (sum < target) { System.out.println("  -> too low, move left pointer"); left++; }
            else { System.out.println("  -> too high, move right pointer"); right--; }
        }
        System.out.println("\nNo two products add up to exactly Rs " + target + ".");
    }
}
