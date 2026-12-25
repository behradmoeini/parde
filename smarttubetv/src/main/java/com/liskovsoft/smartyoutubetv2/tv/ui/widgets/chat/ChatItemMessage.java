package com.liskovsoft.smartyoutubetv2.tv.ui.widgets.chat;

import com.liskovsoft.mediaserviceinterfaces.data.ChatItem;
import com.liskovsoft.mediaserviceinterfaces.data.CommentItem;
import com.liskovsoft.sharedutils.helpers.Helpers;
import com.stfalcon.chatkit.commons.models.IMessage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

public class ChatItemMessage implements IMessage {
    private static final int MAX_LENGTH = 700;
    private static final int LINE_LENGTH = 30;
    /** Lines of a long comment before it's opened */
    static final int COLLAPSED_LINES = 6;
    /** More characters than a real line has: only comments that surely don't fit are shortened */
    private static final int FULL_LINE_LENGTH = 45;
    private String mId;
    private CharSequence mText;
    private ChatItemAuthor mAuthor;
    private Date mCreatedAt;
    private CommentItem mCommentItem;
    // A long comment is shown as several rows: author on the first one, likes and replies on the last one
    private boolean mIsFirstPart = true;
    private boolean mIsLastPart = true;
    private boolean mIsCollapsed;

    public static ChatItemMessage from(ChatItem chatItem) {
        ChatItemMessage message = new ChatItemMessage();
        message.mId = chatItem.getId();
        if (chatItem.getMessage() != null && !chatItem.getMessage().trim().isEmpty()) {
            message.mText = chatItem.getMessage().trim();
        }
        message.mAuthor = ChatItemAuthor.from(chatItem);
        message.mCreatedAt = new Date();

        return message;
    }

    public static ChatItemMessage from(CommentItem commentItem) {
        ChatItemMessage message = new ChatItemMessage();
        message.mId = commentItem.getId();
        if (commentItem.getMessage() != null && !commentItem.getMessage().trim().isEmpty()) {
            message.mText = commentItem.getMessage().trim();
        }
        message.mAuthor = ChatItemAuthor.from(commentItem);
        message.mCreatedAt = new Date();
        message.mCommentItem = commentItem;
        message.mIsCollapsed = isLong(message.mText);

        return message;
    }

    /** Doesn't fit in {@link #COLLAPSED_LINES} lines */
    static boolean isLong(CharSequence text) {
        if (text == null) {
            return false;
        }

        int lines = 0;

        for (String line : text.toString().split("\n")) {
            lines += Math.max(1, (width(line) + FULL_LINE_LENGTH - 1) / FULL_LINE_LENGTH);
        }

        return lines > COLLAPSED_LINES;
    }

    /** The whole text: one row, or several ones when it's taller than the screen */
    public List<ChatItemMessage> expand() {
        List<ChatItemMessage> parts = fromSplit(mCommentItem);

        for (ChatItemMessage part : parts) {
            part.mIsCollapsed = false;
        }

        return parts;
    }

    private static List<ChatItemMessage> fromSplit(CommentItem commentItem) {
        if (shouldSplit(commentItem)) {
            List<String> comments = splitByWidth(commentItem.getMessage(), getRealMaxLen(commentItem.getMessage()));
            List<ChatItemMessage> result = new ArrayList<>();
            for (int i = 0; i < comments.size(); i++) {
                String prefix = i > 0 ? "..." : "";
                String postfix = i < (comments.size() - 1) ? "..." : "";
                String comment = prefix + comments.get(i) + postfix;
                ChatItemMessage part = from(new CommentItem() {
                    public String getId() {
                        return String.valueOf(comment.hashCode());
                    }

                    public String getMessage() {
                        return comment;
                    }

                    public String getAuthorName() {
                        return commentItem.getAuthorName();
                    }

                    public String getAuthorPhoto() {
                        return commentItem.getAuthorPhoto();
                    }

                    public String getPublishedDate() {
                        return commentItem.getPublishedDate();
                    }

                    public String getNestedCommentsKey() {
                        return commentItem.getNestedCommentsKey();
                    }

                    public boolean isLiked() {
                        return commentItem.isLiked();
                    }

                    public String getLikeCount() {
                        return commentItem.getLikeCount();
                    }

                    public String getReplyCount() {
                        return commentItem.getReplyCount();
                    }

                    @Override
                    public boolean isEmpty() {
                        return commentItem.isEmpty();
                    }
                });
                part.mIsFirstPart = i == 0;
                part.mIsLastPart = i == comments.size() - 1;
                result.add(part);
            }
            return result;
        }

        return Collections.singletonList(from(commentItem));
    }

    private static boolean shouldSplit(CommentItem commentItem) {
        return commentItem != null && commentItem.getMessage() != null && width(commentItem.getMessage()) > getRealMaxLen(commentItem.getMessage());
    }

    private static int getRealMaxLen(String text) {
        if (text == null) {
            return -1;
        }

        String[] split = text.split("\n");

        if (split.length == 1) {
            return MAX_LENGTH;
        }

        // Measured in display width (see width()): every line takes at least one full line on screen
        int realCount = 0;
        int fakeCount = 0;

        for (String line : split) {
            int lineWidth = width(line);
            int lines = Math.max(1, (lineWidth + LINE_LENGTH - 1) / LINE_LENGTH);
            realCount += lineWidth;
            fakeCount += lines * LINE_LENGTH;

            if (fakeCount > MAX_LENGTH) {
                return realCount;
            }
        }

        return MAX_LENGTH;
    }

    /**
     * Display width: CJK and other full-width characters take about twice the space of Latin ones.
     */
    private static int width(CharSequence text) {
        int width = 0;

        for (int i = 0; i < text.length(); i++) {
            width += isWide(text.charAt(i)) ? 2 : 1;
        }

        return width;
    }

    private static boolean isWide(char c) {
        return (c >= 0x1100 && c <= 0x115F) // Hangul Jamo
                || (c >= 0x2E80 && c <= 0xA4CF) // CJK, Hiragana, Katakana, Bopomofo...
                || (c >= 0xAC00 && c <= 0xD7A3) // Hangul syllables
                || (c >= 0xF900 && c <= 0xFAFF) // CJK compatibility ideographs
                || (c >= 0xFE30 && c <= 0xFE4F) // CJK compatibility forms
                || (c >= 0xFF00 && c <= 0xFF60) // Fullwidth forms
                || (c >= 0xFFE0 && c <= 0xFFE6);
    }

    /**
     * Splits by display width. Breaks at the last space when there is one, otherwise inside the text
     * (CJK text has no spaces, so splitting by words left long comments in one piece).
     */
    private static List<String> splitByWidth(String text, int maxWidth) {
        List<String> result = new ArrayList<>();

        if (maxWidth <= 0) {
            result.add(text);
            return result;
        }

        StringBuilder chunk = new StringBuilder();
        int chunkWidth = 0;

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            chunk.append(c);
            chunkWidth += isWide(c) ? 2 : 1;

            if (chunkWidth > maxWidth) {
                int lastSpace = chunk.lastIndexOf(" ");
                String rest = "";

                if (lastSpace > 0) {
                    rest = chunk.substring(lastSpace + 1);
                    chunk.setLength(lastSpace);
                }

                result.add(chunk.toString());
                chunk = new StringBuilder(rest);
                chunkWidth = width(rest);
            }
        }

        if (chunk.length() > 0) {
            result.add(chunk.toString());
        }

        return result;
    }

    @Override
    public String getId() {
        return mId;
    }

    @Override
    public CharSequence getText() {
        return mText;
    }

    @Override
    public ChatItemAuthor getUser() {
        return mAuthor;
    }

    @Override
    public Date getCreatedAt() {
        return mCreatedAt;
    }

    public boolean isCollapsed() {
        return mIsCollapsed;
    }

    public boolean isFirstPart() {
        return mIsFirstPart;
    }

    public boolean isLastPart() {
        return mIsLastPart;
    }

    /** Keeps the place in a long comment when its row is replaced */
    public void copyPart(ChatItemMessage other) {
        if (other != null && Helpers.equals(mId, other.mId)) {
            mIsFirstPart = other.mIsFirstPart;
            mIsLastPart = other.mIsLastPart;
            mIsCollapsed = other.mIsCollapsed;
        }
    }

    public CommentItem getCommentItem() {
        return mCommentItem;
    }
}
