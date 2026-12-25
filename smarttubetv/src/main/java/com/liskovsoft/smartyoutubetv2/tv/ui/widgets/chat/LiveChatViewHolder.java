package com.liskovsoft.smartyoutubetv2.tv.ui.widgets.chat;

import android.view.View;
import android.widget.TextView;

import com.liskovsoft.smartyoutubetv2.tv.R;
import com.stfalcon.chatkit.messages.MessageHolders;

/**
 * A live chat message in the look of the comments: small picture, grey name, the text under it. No bubble.
 */
public class LiveChatViewHolder extends MessageHolders.IncomingTextMessageViewHolder<ChatItemMessage> {
    private final TextView mAuthor;

    public LiveChatViewHolder(View itemView, Object payload) {
        super(itemView, payload);
        mAuthor = itemView.findViewById(R.id.chat_author);
    }

    @Override
    public void onBind(ChatItemMessage message) {
        super.onBind(message);

        String name = message.getUser().getName();
        // The marks keep '@' in front of Persian and Arabic names
        mAuthor.setText(name != null ? CommentViewHolder.LTR_MARK + name + CommentViewHolder.LTR_MARK : null);

        if (userAvatar.getVisibility() == View.GONE) {
            userAvatar.setVisibility(View.INVISIBLE); // keeps the texts on one line
        }
    }
}
