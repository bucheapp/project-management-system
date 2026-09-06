const ERROR_MESSAGES: Record<string, string> = {
    USER_NOT_FOUND: 'ユーザーが見つかりません。',
};

export const getErrorMessage = (code: string): string => {
    return ERROR_MESSAGES[code] ?? '予期しないエラーが発生しました。';
};
