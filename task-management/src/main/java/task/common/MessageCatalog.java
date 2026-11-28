package task.common;

import java.util.Map;

public final class MessageCatalog {
    private static final Map<String, String> MESSAGES = Map.ofEntries(
            Map.entry("E001", "{項目名}を入力してください。"),
            Map.entry("E002", "{項目名}は{上限}文字以内で入力してください。"),
            Map.entry("E003", "{項目名}の選択内容が無効です。選び直してください。"),
            Map.entry("E004", "期限に有効な日付を入力してください。"),
            Map.entry("E005", "期限は今日以降の日付を指定してください。"),
            Map.entry("E010", "ユーザIDまたはパスワードが違います。"),
            Map.entry("E011", "ログインが必要です。ログインしてください。"),
            Map.entry("E020", "対象のデータが見つかりません。"),
            Map.entry("E021", "この操作を実行する権限がありません。"),
            Map.entry("E022", "操作を確認できませんでした。画面を開き直してください。"),
            Map.entry("E900", "処理を完了できませんでした。時間をおいてやり直してください。"),
            Map.entry("C001", "このタスクと関連するコメントを削除しますか？"),
            Map.entry("C002", "このコメントを削除しますか？"),
            Map.entry("I001", "タスクを登録しました。"),
            Map.entry("I002", "タスクを更新しました。"),
            Map.entry("I003", "タスクを削除しました。"),
            Map.entry("I004", "ログアウトしました。"),
            Map.entry("I005", "コメントを投稿しました。"),
            Map.entry("I006", "コメントを削除しました。"),
            Map.entry("I010", "タスクはありません。"),
            Map.entry("I011", "コメントはありません。")
    );

    private MessageCatalog() {}

    public static String format(String id, Map<String, String> args) {
        String text = MESSAGES.get(id);
        if (text == null) {
            throw new IllegalArgumentException("Unknown message ID");
        }
        for (Map.Entry<String, String> arg : args.entrySet()) {
            text = text.replace("{" + arg.getKey() + "}", arg.getValue());
        }
        return text;
    }
}
