package com.liskovsoft.smartyoutubetv2.tv.ui.dialogs.other;

import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.liskovsoft.mediaserviceinterfaces.data.CommentGroup;
import com.liskovsoft.mediaserviceinterfaces.data.CommentItem;
import com.liskovsoft.sharedutils.helpers.Helpers;
import com.liskovsoft.smartyoutubetv2.common.app.models.playback.ui.CommentsReceiver;
import com.liskovsoft.smartyoutubetv2.common.app.models.playback.ui.CommentsReceiver.Backup;
import com.liskovsoft.smartyoutubetv2.common.app.models.playback.ui.CommentsReceiver.Callback;
import com.liskovsoft.smartyoutubetv2.common.prefs.PlayerTweaksData;
import com.liskovsoft.smartyoutubetv2.tv.R;
import com.liskovsoft.smartyoutubetv2.tv.ui.mod.leanback.preference.LeanbackPreferenceDialogFragment;
import com.liskovsoft.smartyoutubetv2.tv.ui.widgets.chat.ChatItemMessage;
import com.liskovsoft.smartyoutubetv2.tv.ui.widgets.chat.CommentViewHolder;
import com.liskovsoft.smartyoutubetv2.tv.util.ViewUtil;
import com.stfalcon.chatkit.commons.models.IMessage;
import com.stfalcon.chatkit.messages.MessageHolders;
import com.stfalcon.chatkit.messages.MessagesList;
import com.stfalcon.chatkit.messages.MessagesListAdapter;

import java.util.List;

public class CommentsPreferenceDialogFragment extends LeanbackPreferenceDialogFragment {
    private static final String SENDER_ID = CommentsPreferenceDialogFragment.class.getSimpleName();
    private boolean mIsTransparent;
    private CommentsReceiver mCommentsReceiver;
    private CommentGroup mCurrentGroup;
    private List<ChatItemMessage> mBackupMessages;
    private ChatItemMessage mFocusedMessage;
    private MessagesListAdapter<ChatItemMessage> mAdapter;
    private boolean mKeepFocus;

    private static class CommentsBackup implements Backup {
        public CommentsBackup(List<ChatItemMessage> backupMessages, ChatItemMessage focusedMessage, CommentGroup currentGroup) {
            this.backupMessages = backupMessages;
            this.focusedMessage = focusedMessage;
            this.currentGroup = currentGroup;
        }

        public final List<ChatItemMessage> backupMessages;
        public final ChatItemMessage focusedMessage;
        public final CommentGroup currentGroup;
    }

    public static CommentsPreferenceDialogFragment newInstance(CommentsReceiver commentsReceiver, String key) {
        final Bundle args = new Bundle(1);
        args.putString(ARG_KEY, key);

        final CommentsPreferenceDialogFragment
                fragment = new CommentsPreferenceDialogFragment();
        fragment.setArguments(args);
        fragment.mCommentsReceiver = commentsReceiver;

        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        final View view = inflater.inflate(R.layout.modern_comments_fragment, container,
                false);

        if (mCommentsReceiver == null) {
            return view;
        }

        MessagesList messagesList = (MessagesList) view.findViewById(R.id.messagesList);
        initHeading(view, messagesList);
        initList(messagesList);
        messagesList.requestFocus(); // hold focus even when there's no messages
        mCommentsReceiver.setCallback(new Callback() {
            @Override
            public void onCommentGroup(CommentGroup commentGroup) {
                if (commentGroup == null || commentGroup.getComments() == null) {
                    mAdapter.setLoadingMessage(mCommentsReceiver.getErrorMessage());
                    return;
                }

                ChatItemMessage firstMessage = null;

                for (CommentItem commentItem : commentGroup.getComments()) {
                    ChatItemMessage message = ChatItemMessage.from(commentItem);
                    if (firstMessage == null && IMessage.checkMessage(message)) {
                        firstMessage = message;
                    }
                    appendMessage(message);
                }
                if (mAdapter.getMessagesCount() == 0) { // No comments under the video
                    mAdapter.setLoadingMessage(mCommentsReceiver.getErrorMessage());
                }
                if (mCurrentGroup == null || mCurrentGroup.getNextCommentsKey() == null) {
                    mAdapter.scrollToTop();
                }
                if (mCurrentGroup == null && !mKeepFocus) { // Just opened
                    focusMessage(messagesList, firstMessage);
                }
                mCurrentGroup = commentGroup;

                // Fix small replies list that can be continued (Show more replies link).
                // On the such list 'onLoadMore' isn't called.
                if (mAdapter.getItemCount() <= 10 && mCurrentGroup.getNextCommentsKey() != null) {
                    mCommentsReceiver.onLoadMore(mCurrentGroup);
                }
            }

            @Override
            public void onBackup(Backup backup) {
                mBackupMessages = ((CommentsBackup) backup).backupMessages;
                mFocusedMessage = ((CommentsBackup) backup).focusedMessage;
                mCurrentGroup = ((CommentsBackup) backup).currentGroup;
                mAdapter.addToEnd(mBackupMessages, false);
                mAdapter.setFocusedMessage(mFocusedMessage);
                if (mAdapter.getMessagesCount() == 0) { // No comments under the video
                    mAdapter.setLoadingMessage(mCommentsReceiver.getErrorMessage());
                }
                mAdapter.scrollToPosition(mAdapter.getMessagePosition(mFocusedMessage));
                focusMessage(messagesList, mFocusedMessage);
            }

            @Override
            public void onSync(CommentItem commentItem) {
                ChatItemMessage message = ChatItemMessage.from(commentItem);
                message.copyPart(mFocusedMessage);
                syncMessage(message);
            }
        });

        mKeepFocus = false;

        if (mBackupMessages == null) {
            mCommentsReceiver.onStart();
        } else {
            mAdapter.addToEnd(mBackupMessages, false);
            mAdapter.setFocusedMessage(mFocusedMessage);
            mAdapter.scrollToPosition(mAdapter.getMessagePosition(mFocusedMessage));
            focusMessage(messagesList, mFocusedMessage);
        }

        if (mIsTransparent) {
            // Enable transparent shadow outline on parent (R.id.settings_preference_fragment_container)
            ViewUtil.enableTransparentDialog(getActivity(), getParentFragment().getView());
            // Enable transparency on child fragment itself (isn't attached to parent yet)
            ViewUtil.enableTransparentDialog(getActivity(), view);
        }

        if (PlayerTweaksData.instance(getActivity()).isCommentsPlacedLeft()) {
            ViewUtil.enableLeftDialog(getActivity(), container);
        }

        return view;
    }

    private void initHeading(View view, MessagesList messagesList) {
        TextView heading = view.findViewById(R.id.comments_heading);
        SpannableStringBuilder title = new SpannableStringBuilder(
                getString(mCommentsReceiver.isReplies() ? R.string.comment_replies_title : R.string.comments_title));

        if (!TextUtils.isEmpty(mCommentsReceiver.getCommentsCount())) {
            int start = title.length();
            title.append("  ").append(mCommentsReceiver.getCommentsCount());
            title.setSpan(new ForegroundColorSpan(ContextCompat.getColor(view.getContext(), R.color.modern_text_secondary)),
                    start, title.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            title.setSpan(new RelativeSizeSpan(0.75f), start, title.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        heading.setText(title);

        if (!mCommentsReceiver.isSortable()) {
            return;
        }

        View top = view.findViewById(R.id.comments_top);
        View newest = view.findViewById(R.id.comments_newest);
        view.findViewById(R.id.comments_sort).setVisibility(View.VISIBLE);
        top.setSelected(!mCommentsReceiver.isNewestFirst());
        newest.setSelected(mCommentsReceiver.isNewestFirst());

        View.OnClickListener listener = v -> {
            boolean newestFirst = v == newest;

            if (newestFirst == mCommentsReceiver.isNewestFirst()) {
                return;
            }

            top.setSelected(!newestFirst);
            newest.setSelected(newestFirst);
            mKeepFocus = true; // stay on the button
            mCurrentGroup = null;
            mFocusedMessage = null;
            initList(messagesList);
            mCommentsReceiver.setNewestFirst(newestFirst);
        };

        top.setOnClickListener(listener);
        newest.setOnClickListener(listener);
    }

    /**
     * New adapter for each order of the comments: the old one remembers how far it was scrolled.
     */
    private void initList(MessagesList messagesList) {
        MessageHolders holders = new MessageHolders()
                .setIncomingTextConfig(CommentViewHolder.class, R.layout.modern_comment_item);
        mAdapter = new MessagesListAdapter<>(SENDER_ID, holders, (imageView, url, payload) ->
                Glide.with(messagesList.getContext())
                    .load(CommentViewHolder.sharpAvatar(url))
                    .apply(ViewUtil.glideOptions())
                    .circleCrop() // resize image
                    .into(imageView));
        mAdapter.setLoadMoreListener((page, totalItemsCount) -> {
            if (mCurrentGroup != null) {
                mCommentsReceiver.onLoadMore(mCurrentGroup);
            }
        });
        mAdapter.setOnMessageViewClickListener((v, message) -> {
            if (message.isCollapsed()) {
                expandMessage(messagesList, message);
            } else {
                mCommentsReceiver.onCommentClicked(message.getCommentItem());
            }
        });
        mAdapter.setOnMessageViewLongClickListener((v, message) -> mCommentsReceiver.onCommentLongClicked(message.getCommentItem()));
        mAdapter.setOnMessageViewFocusListener((view1, message) -> mFocusedMessage = message);
        messagesList.clearOnScrollListeners();
        messagesList.setAdapter(mAdapter);
        mAdapter.enableStackFromEnd(true);
        mAdapter.setLoadingMessage(mCommentsReceiver.getLoadingMessage());
    }

    private void expandMessage(MessagesList messagesList, ChatItemMessage message) {
        List<ChatItemMessage> parts = message.expand();
        mFocusedMessage = parts.get(0);
        mAdapter.setFocusedMessage(mFocusedMessage);
        mAdapter.replace(message, parts);
        focusMessage(messagesList, mFocusedMessage);
    }

    /**
     * The adapter focuses a row while binding it, but the row may be replaced before it's shown.
     * Then the list itself or another row holds the focus and the first press jumps to the middle.
     */
    private void focusMessage(MessagesList messagesList, ChatItemMessage message) {
        if (message == null) {
            return;
        }

        // The nested post runs after the layout of the new rows
        messagesList.postOnAnimation(() -> messagesList.post(() -> {
            RecyclerView.ViewHolder holder = messagesList.findViewHolderForAdapterPosition(mAdapter.getMessagePosition(message));

            if (holder != null) {
                holder.itemView.requestFocus();
            }
        }));
    }

    private void appendMessage(ChatItemMessage message) {
        mAdapter.addToStart(message, false);

        if (mFocusedMessage == null && IMessage.checkMessage(message)) {
            mFocusedMessage = message;
            if (!mKeepFocus) {
                mAdapter.setFocusedMessage(message);
            }
        }
    }

    private void syncMessage(ChatItemMessage message) {
        mAdapter.update(message);

        if ((mFocusedMessage == null || Helpers.equals(mFocusedMessage.getId(), message.getId())) && IMessage.checkMessage(message)) {
            mFocusedMessage = message;
            mAdapter.setFocusedMessage(message);
        }
    }

    public void enableTransparent(boolean enable) {
        mIsTransparent = enable;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        backupMessages();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mCommentsReceiver != null && mFocusedMessage != null) {
            mCommentsReceiver.onFinish(new CommentsBackup(mBackupMessages, mFocusedMessage, mCurrentGroup));
        }
    }

    private void backupMessages() {
        mBackupMessages = mAdapter != null ? mAdapter.getMessages() : null;
    }
}
