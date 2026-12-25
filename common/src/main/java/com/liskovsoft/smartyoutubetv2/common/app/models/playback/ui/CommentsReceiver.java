package com.liskovsoft.smartyoutubetv2.common.app.models.playback.ui;

import com.liskovsoft.mediaserviceinterfaces.data.CommentGroup;
import com.liskovsoft.mediaserviceinterfaces.data.CommentItem;

public interface CommentsReceiver {
    interface Callback {
        void onCommentGroup(CommentGroup commentGroup);
        void onBackup(Backup backup);
        void onSync(CommentItem commentItem);
    }
    interface Backup {}
    void addCommentGroup(CommentGroup commentGroup);
    void loadBackup(Backup backup);
    void sync(CommentItem commentItem);
    void setCallback(Callback callback);
    void onLoadMore(CommentGroup commentGroup);
    void onStart();
    void onCommentClicked(CommentItem commentItem);
    void onCommentLongClicked(CommentItem commentItem);
    void onFinish(Backup backup);
    /** The answers to one comment, not the comments of the video */
    boolean isReplies();
    /** Short number of all the comments or null */
    String getCommentsCount();
    /** The comments can be shown in two orders: top and newest */
    boolean isSortable();
    boolean isNewestFirst();
    /** Loads the comments again in the other order */
    void setNewestFirst(boolean newestFirst);
    String getLoadingMessage();
    String getErrorMessage();
}
