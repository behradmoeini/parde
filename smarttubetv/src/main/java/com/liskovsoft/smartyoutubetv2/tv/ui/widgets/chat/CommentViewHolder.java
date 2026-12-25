package com.liskovsoft.smartyoutubetv2.tv.ui.widgets.chat;

import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.liskovsoft.mediaserviceinterfaces.data.CommentItem;
import com.liskovsoft.smartyoutubetv2.tv.R;
import com.stfalcon.chatkit.messages.MessageHolders;

/**
 * A comment the way YouTube shows it: small author and date, the text, then likes and replies. No bubble.
 */
public class CommentViewHolder extends MessageHolders.IncomingTextMessageViewHolder<ChatItemMessage> {
    private static final int MAX_LINES = 50; // very tall rows crash the list
    static final String LTR_MARK = "\u200E";
    private final View mHeader;
    private final TextView mAuthor;
    private final TextView mDate;
    private final View mMore;
    private final View mFooter;
    private final ImageView mLikeIcon;
    private final TextView mLikes;
    private final TextView mReplies;

    public CommentViewHolder(View itemView, Object payload) {
        super(itemView, payload);
        mHeader = itemView.findViewById(R.id.comment_header);
        mAuthor = itemView.findViewById(R.id.comment_author);
        mDate = itemView.findViewById(R.id.comment_date);
        mMore = itemView.findViewById(R.id.comment_more);
        mFooter = itemView.findViewById(R.id.comment_footer);
        mLikeIcon = itemView.findViewById(R.id.comment_like_icon);
        mLikes = itemView.findViewById(R.id.comment_likes);
        mReplies = itemView.findViewById(R.id.comment_replies);
    }

    @Override
    public void onBind(ChatItemMessage message) {
        super.onBind(message);

        CommentItem comment = message.getCommentItem();

        if (comment == null) {
            return;
        }

        // Keeps the texts of all the rows on one line, also without a picture
        if (!message.isFirstPart() || userAvatar.getVisibility() == View.GONE) {
            userAvatar.setVisibility(View.INVISIBLE);
        }

        mHeader.setVisibility(message.isFirstPart() ? View.VISIBLE : View.GONE);
        // The marks keep '@' in front of Persian and Arabic names
        mAuthor.setText(comment.getAuthorName() != null ? LTR_MARK + comment.getAuthorName() + LTR_MARK : null);
        mDate.setText(comment.getPublishedDate());

        text.setMaxLines(message.isCollapsed() ? ChatItemMessage.COLLAPSED_LINES : MAX_LINES);
        mMore.setVisibility(message.isCollapsed() ? View.VISIBLE : View.GONE);

        mFooter.setVisibility(message.isLastPart() ? View.VISIBLE : View.GONE);
        mLikeIcon.setImageResource(comment.isLiked() ? R.drawable.modern_ic_thumb_up_filled : R.drawable.modern_ic_thumb_up);
        mLikes.setText(comment.getLikeCount());
        mReplies.setText(comment.getReplyCount());
        mReplies.setVisibility(TextUtils.isEmpty(comment.getReplyCount()) ? View.GONE : View.VISIBLE);
    }

    /** The service gives tiny pictures, letters on them are blurry on a TV */
    public static String sharpAvatar(String url) {
        return url != null ? url.replaceFirst("=s\\d+-", "=s176-") : null;
    }
}
