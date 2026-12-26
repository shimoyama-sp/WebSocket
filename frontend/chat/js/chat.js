const BASE_HTTP = '';
const BASE_WS = 'wss://localhost';
const roomId = new URLSearchParams(location.search).get('roomId');

let ws;

document.addEventListener("DOMContentLoaded", () => {
    initialize();
});

async function initialize() {

    if (!roomId) {
        alert("roomId が指定されていません");
        return;
    }

    // 先にWS接続
    await connectWebSocket();

    // 部屋情報取得
    const response = await fetch(
        `${BASE_HTTP}/api/chat/room?roomId=${encodeURIComponent(roomId)}`, {
        method: 'GET',
        credentials: 'include' // Cookieを受け取るために必須
    });

    const room = await response.json();

    // 画面初期化
    document.getElementById('roomName').textContent = room.name;
    document.getElementById('memberCount').textContent = "(参加人数：" + room.count + "人)";

    document.getElementById("sendButton").addEventListener("click", sendMessage);

    document.getElementById("messageInput").addEventListener("keydown", event => {
        if (event.key === "Enter" && !event.isComposing) {
            sendMessage();
        }
    });

    // 退出処理
    document.getElementById("leaveButton").addEventListener("click", leaveRoom);

	// 発言単位のコピー処理
	document.getElementById("chatArea").addEventListener("click", copyMessage);
	
	// チャット履歴の保存
	document.getElementById("saveChatButton").addEventListener("click", saveChat);

}

async function connectWebSocket() {

    return new Promise((resolve, reject) => {

        ws = new WebSocket(
            `${BASE_WS}/ws/chat?roomId=${encodeURIComponent(roomId)}`
        );

        ws.onopen = () => {
            console.log("ws connected");
            resolve();
        };

        ws.onerror = error => {
            reject(error);
            addSystemMessage("接続エラー。再度入室してください。");
        };

        ws.onmessage = event => {

            const chat = JSON.parse(event.data);

			updateMemberCount(chat.memberCount);

            if (chat.messageType === "SYSTEM") {
                const datetime = new Date(
                    chat.messageDateTime)
                    .toLocaleTimeString(
                        "ja-JP",
                        {
                            year: "numeric",
                            month: "2-digit",
                            day: "2-digit",
                            hour: "2-digit",
                            minute: "2-digit",
                            second: "2-digit"
                        });
                addSystemMessage("[" + datetime + "] " + chat.message);
                return;
            }

            const chatArea = document.getElementById("chatArea");

            const messageDiv = document.createElement("div");
            messageDiv.className = "message";

            const userDiv = document.createElement("div");
            userDiv.className = "user";
            userDiv.textContent = chat.username;

            const textDiv = document.createElement("div");
			textDiv.className = "message-body";
            textDiv.textContent = chat.message;

            const timeDiv = document.createElement("div");
            timeDiv.className = "time";

            timeDiv.textContent =
                new Date(
                    chat.messageDateTime)
                    .toLocaleTimeString(
                        "ja-JP",
                        {
                            year: "numeric",
                            month: "2-digit",
                            day: "2-digit",
                            hour: "2-digit",
                            minute: "2-digit",
                            second: "2-digit"
                        });
						
            const buttomDiv = document.createElement("button");
			buttomDiv.className = "copy-button";
			buttomDiv.setAttribute("type", "button");
			buttomDiv.setAttribute("title", "コピー");
			buttomDiv.setAttribute("aria-label", "この発言をコピー");
			buttomDiv.textContent = "\u{1F4CB}";

            messageDiv.appendChild(userDiv);
            messageDiv.appendChild(textDiv);
            messageDiv.appendChild(timeDiv);
			messageDiv.appendChild(buttomDiv);
			
            chatArea.appendChild(messageDiv);
        };
    });
}

function sendMessage() {

    const messageInput = document.getElementById("messageInput");
    const message = messageInput.value.trim();

    if (!message) {
        return;
    }

    ws.send(
        JSON.stringify({
            roomId: roomId,
            message: message
        })
    );

    messageInput.value = "";
}

function addSystemMessage(message) {

    const chatArea = document.getElementById("chatArea");
    const div = document.createElement("div");

    div.className = "system-message";
    div.textContent = message;

    chatArea.appendChild(div);
}

function updateMemberCount(count) {
	const countArea = document.getElementById("memberCount");
	countArea.textContent = `(参加人数：${count}人)`;
}

async function leaveRoom() {

    try {

        await fetch(
            `/api/chat/leave?roomId=${encodeURIComponent(roomId)}`,
            {
                method: "GET",
                credentials: "include"
            });

    } finally {

        location.href = "./lobby.html";
    }
}

/**
 * チャットメッセージをクリップボードにコピーする。
 *
 * @param {MouseEvent} event クリックイベント
 */
async function copyMessage(event) {

    // コピーボタン以外のクリックは無視
    const button = event.target.closest(".copy-button");

    if (!button) {
        return;
    }

    // コピー対象のメッセージを取得
    const message = button.closest(".message");

    if (!message) {
        return;
    }

    // 発言情報を取得
    const user = message.querySelector(".user").textContent;
    const time = message.querySelector(".time").textContent;
    const body = message.querySelector(".message-body").textContent;

    // コピーする文字列を生成
    const text = `[${time}] ${user}\n${body}`;

    try {
        // クリップボードにコピー
        await navigator.clipboard.writeText(text);

        // コピー成功を表示
        button.textContent = "✓";
        button.title = "コピーしました";

        // 元のアイコンに戻す
        setTimeout(() => {
            button.textContent = "\u{1F4CB}";
            button.title = "コピー";
        }, 1500);

    } catch (error) {
        console.error("クリップボードへのコピーに失敗:", error);
        alert("コピーに失敗しました。");
    }
}

/**
 * チャット履歴をテキストファイルとして保存する。
 */
function saveChat() {

    const chatArea = document.getElementById("chatArea");

    const lines = [];

    // メッセージを表示順に取得
    for (const element of chatArea.children) {

        // システムメッセージ
        if (element.classList.contains("system-message")) {
            lines.push(element.textContent.trim());
            continue;
        }

        // 通常メッセージ
        if (element.classList.contains("message")) {

            const user = element.querySelector(".user")?.textContent ?? "";
            const time = element.querySelector(".time")?.textContent ?? "";
            const body = element.querySelector(".message-body")?.textContent ?? "";

            lines.push(`[${time}] ${user}\n${body}`);
        }
    }

    if (lines.length === 0) {
        alert("保存するチャット履歴がありません。");
        return;
    }

    // テキストデータを生成
    const text = lines.join("\n\n");

    // UTF-8 のテキストファイルを生成
    const blob = new Blob(
        ["\uFEFF", text],
        { type: "text/plain;charset=utf-8" }
    );

    const url = URL.createObjectURL(blob);

    // ダウンロード
    const link = document.createElement("a");
    link.href = url;
    link.download = `chat-${roomId}.txt`;

    document.body.appendChild(link);
    link.click();
    link.remove();

    // 一時 URL を解放
    setTimeout(() => URL.revokeObjectURL(url), 1000);
}