const ERROR_MESSAGES: Record<string, string> = {
    USER_NOT_FOUND: 'ユーザーが見つかりません。',
    TASK_NOT_FOUND: 'タスクが見つかりません。',
    PROJECT_NOT_FOUND: 'プロジェクトが見つかりません。',
    PROJECT_ROLE_NOT_FOUND: 'プロジェクトのロールが見つかりません。',
    PROJECT_PERMISSION_NOT_FOUND: 'プロジェクトの権限が見つかりません。',
    MEMBER_NOT_FOUND: 'メンバーが見つかりません。',
    EVENT_NOT_FOUND: 'イベントが見つかりません。',
    DOCUMENT_NOT_FOUND: 'ドキュメントが見つかりません。',
    COMMENT_NOT_FOUND: 'コメントが見つかりません。',
    ANNOUNCEMENT_NOT_FOUND: 'お知らせが見つかりません。',
    REFRESH_TOKEN_NOT_FOUND: 'リフレッシュトークンが見つかりません。',
    DISPLAY_NAME_ALREADY_EXISTS: 'この表示名は既に使用されています。',
    EMAIL_ALREADY_EXISTS: 'このメールアドレスは既に使用されています。',
    PROJECT_ARCHIVED: 'このプロジェクトはアーカイブされています。',
    PROJECT_PERMISSION_DENIED: '権限が足りません。',
    MEMBER_ACCESS_DENIED: 'メンバーへのアクセス権限がありません。',
    DOCUMENT_UPLOAD_FAILED: 'ドキュメントのアップロードに失敗しました。',
    INVALID_IMAGE: '無効な画像です。',
    INVALID_IMAGE_SIZE: '画像サイズが不正です。',
    INVALID_IMAGE_FORMAT: '画像形式が不正です。',
    IMAGE_UPLOAD_FAILED: '画像のアップロードに失敗しました。',
    DISPLAY_NAME_GENERATION_FAILED: '表示名の生成に失敗しました。',
    ACCESS_TOKEN_GENERATION_FAILED: 'アクセストークンの生成に失敗しました。',
    MEMBER_PENDING: 'このメンバーは承認待ちです。',
    MEMBER_ALREADY_EXISTS: 'このメンバーは既に存在します。',
};

export const getErrorMessage = (code: string): string => {
    return ERROR_MESSAGES[code] ?? '予期しないエラーが発生しました。';
};
