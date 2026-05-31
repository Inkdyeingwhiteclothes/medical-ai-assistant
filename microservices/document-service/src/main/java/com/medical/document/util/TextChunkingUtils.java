package com.medical.document.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TextChunkingUtils {

    private static final Pattern PARAGRAPH_BOUNDARY = Pattern.compile("\\n\\s*\\n+");
    private static final Pattern SENTENCE_BOUNDARY = Pattern.compile("[。！？!?；;.]|\\n");

    private TextChunkingUtils() {
    }

    public static List<String> chunkByParagraphAndSentence(String text, int chunkSize, int overlap) {
        if (text == null || text.trim().isEmpty()) {
            return Collections.emptyList();
        }

        int safeChunkSize = Math.max(100, chunkSize);
        int safeOverlap = Math.max(0, Math.min(overlap, safeChunkSize / 2));
        String normalizedText = normalizeText(text);

        List<String> chunks = new ArrayList<>();
        int start = 0;
        while (start < normalizedText.length()) {
            int targetEnd = Math.min(start + safeChunkSize, normalizedText.length());
            int end = targetEnd;

            if (targetEnd < normalizedText.length()) {
                end = findBestBoundary(normalizedText, start, targetEnd, safeChunkSize);
                if (end <= start) {
                    end = targetEnd;
                }
            }

            String chunk = normalizedText.substring(start, end).trim();
            if (!chunk.isEmpty()) {
                chunks.add(chunk);
            }

            if (end >= normalizedText.length()) {
                break;
            }
//文本切割时进行微小重叠
            int nextStart = Math.max(start + 1, end - safeOverlap);
            nextStart = skipLeadingWhitespace(normalizedText, nextStart);
            if (nextStart <= start) {
                nextStart = Math.min(normalizedText.length(), start + Math.max(1, safeChunkSize - safeOverlap));
            }
            start = nextStart;
        }

        return chunks;
    }

    private static int findBestBoundary(String text, int start, int targetEnd, int chunkSize) {
        int minChunkLength = Math.max(80, chunkSize / 3);
        int relativeMin = Math.min(targetEnd - start, minChunkLength);

        int paragraphBoundary = findLastBoundary(text, start, targetEnd, PARAGRAPH_BOUNDARY, relativeMin);
        if (paragraphBoundary > start) {
            return paragraphBoundary;
        }

        int sentenceBoundary = findLastBoundary(text, start, targetEnd, SENTENCE_BOUNDARY, relativeMin);
        if (sentenceBoundary > start) {
            return sentenceBoundary;
        }

        return targetEnd;
    }

    private static int findLastBoundary(String text, int start, int end, Pattern pattern, int minRelativeIndex) {
        Matcher matcher = pattern.matcher(text.substring(start, end));
        int boundary = -1;
        while (matcher.find()) {
            if (matcher.end() >= minRelativeIndex) {
                boundary = matcher.end();
            }
        }
        return boundary < 0 ? -1 : start + boundary;
    }

    private static int skipLeadingWhitespace(String text, int index) {
        int cursor = Math.max(0, index);
        while (cursor < text.length() && Character.isWhitespace(text.charAt(cursor))) {
            cursor++;
        }
        return cursor;
    }

    private static String normalizeText(String text) {
        return text.replace("\r\n", "\n")
                .replace('\r', '\n')
                .replaceAll("[ \\t]+\\n", "\n")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();
    }
}
