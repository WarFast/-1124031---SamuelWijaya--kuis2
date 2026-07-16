import java.util.*;

// --- Custom Exceptions ---
class EmptyListException extends Exception { public EmptyListException(String m) { super(m); } }
class EmptyInputException extends Exception { public EmptyInputException(String m) { super(m); } }
class InvalidNumberException extends Exception { public InvalidNumberException(String m) { super(m); } }

// --- Base Class & Subclasses ---
abstract class AuctionItem {
    String name;
    double totalHarga;
    int totalUnit;

    public AuctionItem(String name, double totalHarga, int totalUnit) {
        this.name = name;
        this.totalHarga = totalHarga;
        this.totalUnit = totalUnit;
    }

    public double getHargaSatuan() { return totalHarga / totalUnit; }
    public abstract String getDetails();
}

class Potion extends AuctionItem {
    int hpRestore, manaRestore;
    public Potion(String n, double th, int tu, int hp, int mp) { super(n, th, tu); this.hpRestore = hp; this.manaRestore = mp; }
    public String getDetails() { return String.format("%s, HP: %d, MP: %d", name, hpRestore, manaRestore); }
}

class Weapon extends AuctionItem {
    double attack;
    String type;
    public Weapon(String n, double th, double atk, String type) { super(n, th, 1); this.attack = atk; this.type = type; }
    public String getDetails() { return String.format("%s, Atk: %.1f, Type: %s", name, attack, type); }
}

class Armor extends AuctionItem {
    double defense;
    String type;
    public Armor(String n, double th, double def, String type) { super(n, th, 1); this.defense = def; this.type = type; }
    public String getDetails() { return String.format("%s, Def: %.1f, Type: %s", name, defense, type); }
}

// --- CLI Utility ---
class CLIUtil {
    private static Scanner scanner = new Scanner(System.in);
    public static String getString(String prompt) throws EmptyInputException {
        System.out.print(prompt);
        String input = scanner.nextLine();
        if (input.trim().isEmpty()) throw new EmptyInputException("Input tidak boleh kosong!");
        return input;
    }
    public static double getNumber(String prompt) throws InvalidNumberException {
        try { return Double.parseDouble(getString(prompt)); }
        catch (Exception e) { throw new InvalidNumberException("Input harus berupa angka!"); }
    }
}

// --- Main App ---
public class kuis2 {
    static List<Potion> potions = new ArrayList<>();
    static List<Weapon> weapons = new ArrayList<>();
    static List<Armor> armors = new ArrayList<>();

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n--- Menu Lelang ---");
            System.out.println("1. Tambah Barang\n2. Tampilkan Berdasarkan Total Harga\n3. Tampilkan Berdasarkan Harga Satuan\n0. Keluar");
            String choice = sc.nextLine();
            try {
                if (choice.equals("1")) tambahBarang();
                else if (choice.equals("2")) tampilkan(true);
                else if (choice.equals("3")) tampilkan(false);
                else if (choice.equals("0")) break;
            } catch (Exception e) { System.out.println("Error: " + e.getMessage()); }
        }
    }

    static void tambahBarang() throws Exception {
        String cat = CLIUtil.getString("Kategori (Potion/Weapon/Armor): ");
        String name = CLIUtil.getString("Nama: ");
        double harga = CLIUtil.getNumber("Total Harga: ");
        
        if (cat.equalsIgnoreCase("Potion")) {
            int unit = (int) CLIUtil.getNumber("Total Unit: ");
            int hp = (int) CLIUtil.getNumber("HP Restore: ");
            int mp = (int) CLIUtil.getNumber("Mana Restore: ");
            potions.add(new Potion(name, harga, unit, hp, mp));
        } else if (cat.equalsIgnoreCase("Weapon")) {
            double atk = CLIUtil.getNumber("Attack Value: ");
            String type = CLIUtil.getString("Type (Sword/Axe/Spear/Bow): ");
            weapons.add(new Weapon(name, harga, atk, type));
        } else if (cat.equalsIgnoreCase("Armor")) {
            double def = CLIUtil.getNumber("Defense Value: ");
            String type = CLIUtil.getString("Type (Heavy/Medium/Light): ");
            armors.add(new Armor(name, harga, def, type));
        }
    }

    static void tampilkan(boolean byTotal) throws EmptyListException {
        List<AuctionItem> all = new ArrayList<>();
        all.addAll(potions); all.addAll(weapons); all.addAll(armors);
        if (all.isEmpty()) throw new EmptyListException("Daftar barang kosong!");

        all.sort(byTotal ? Comparator.comparingDouble(a -> a.totalHarga) : Comparator.comparingDouble(AuctionItem::getHargaSatuan));

        for (AuctionItem i : all) {
            System.out.printf("%s, Total Unit: %d, Total Harga: %.0f %s%n", 
                i.name, i.totalUnit, i.totalHarga, 
                byTotal ? "" : String.format("(harga satuan @%.1f)", i.getHargaSatuan()));
        }
    }
}