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

            messageDiv.appendChild(userDiv);
            messageDiv.appendChild(textDiv);
            messageDiv.appendChild(timeDiv);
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