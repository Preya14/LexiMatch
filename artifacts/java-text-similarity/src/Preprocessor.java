public class Preprocessor {
    public static String cleanText(String text) {
        if (text == null) {
            return "";
        }

        text = text.toLowerCase();
        text = text.replaceAll("[^a-zA-Z0-9 ]", "");
        text = text.replaceAll("\\s+", " ").trim();
        return text;
    }

    public static String[] toWords(String text) {
        if (text == null || text.trim().isEmpty()) {
            return new String[0];
        }

        return text.split(" ");
    }
}
