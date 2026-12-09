public class Preprocessor {
    public static String cleanText(String text) {
        if (text == null) {
            return "";
        }
        return text
            .toLowerCase()
            .replaceAll("[^a-z0-9]+", " ")
            .trim();
    }

    public static String[] toWords(String cleanedText) {
        if (cleanedText == null || cleanedText.isBlank()) {
            return new String[0];
        }
        return cleanedText.split("\\s+");
    }
}
