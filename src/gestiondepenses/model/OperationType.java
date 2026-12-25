package gestiondepenses.model;

public enum OperationType {
    REVENU("Revenu"),
    DEPENSE("Dépense");

    private final String label;

    OperationType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    // ✅ ALWAYS show French label in UI
    @Override
    public String toString() {
        return label;
    }

    // ✅ Safe parser for CSV/DB values (handles accents + old values)
    public static OperationType fromString(String s) {
        if (s == null) return null;

        String t = s.trim();

        // normalize common encoding/accent issues
        t = t.replace('�', 'e'); // handles "D�pense"
        t = t.replace("É", "E").replace("é", "e");
        t = t.replace("È", "E").replace("è", "e");
        t = t.replace("Ê", "E").replace("ê", "e");
        t = t.replace("À", "A").replace("à", "a");
        t = t.replace("Ç", "C").replace("ç", "c");

        t = t.toUpperCase();

        // accept many formats
        if (t.equals("REVENU") || t.equals("REVENUE") || t.contains("REV")) return REVENU;
        if (t.equals("DEPENSE") || t.equals("DEPENSES") || t.contains("DEP")) return DEPENSE;

        // as last try: exact enum names
        try {
            return OperationType.valueOf(t);
        } catch (Exception e) {
            return null;
        }
    }
}
