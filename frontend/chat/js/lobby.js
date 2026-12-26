const BASE_HTTP = '';

window.addEventListener("load", loadLobby);

async function loadLobby() {
	
	// ユーザ情報取得
	if(! await loadCurrentUser()){
		alert("ユーザ情報取得失敗の為、ログインからやり直してください。");
		return;
	}
	
	const response = await fetch(`${BASE_HTTP}/api/chat/lobby`, {
		method: 'GET',
		credentials: 'include' // Cookieを受け取るために必須
	});
	const rooms = await response.json();
	const roomList = document.getElementById("room-list");

	roomList.innerHTML = "";

	rooms.forEach(room => {

		const div = document.createElement("div");

		div.className = "room";

		div.innerHTML =
			`
            <div class="room-name">
                &#128172;${room.name}
            </div>

            <div class="room-users">
                参加者: ${room.count}名
            </div>

            <button onclick="joinRoom('${room.roomId}')">
                入室
            </button>

            <button onclick="deleteRoom('${room.roomId}')">
                閉鎖
            </button>
            `;

		roomList.appendChild(div);
	});
	
	document.getElementById('addRoomBtn').addEventListener('click', async () => {
		const roomName = document.getElementById('roomName').value.trim();

		if (!roomName) {
			alert('チャットルーム名を入力してください。');
			return;
		}

		try {
			const response = await fetch(
				`${BASE_HTTP}/api/chat/add?roomName=${encodeURIComponent(roomName)}`,
				{
					method: 'GET',
					credentials: 'include' // Cookieを受け取るために必須
				}
			);

			const data = await response.json();

			if (data.result === 'SUCCESS') {
				location.href = `./chat.html?roomId=${encodeURIComponent(data.roomId)}`;
			} else {
				alert(data.message || 'チャットルームの作成に失敗しました。');
			}
		} catch (err) {
			console.error(err);
			alert('通信エラーが発生しました。');
		}
	});
	
	document.getElementById('logoutBtn').addEventListener('click', async () => {
		logout();
	});

}

function joinRoom(roomId){
	location.href = `./chat.html?roomId=${encodeURIComponent(roomId)}`;
}

async function deleteRoom(roomId){
	try {
		const response = await fetch(
			`${BASE_HTTP}/api/chat/room?roomId=${encodeURIComponent(roomId)}`,
			{
				method: 'DELETE',
				credentials: 'include' // Cookieを受け取るために必須
			}
		);

		const data = await response.json();

		if (data.result === 'SUCCESS') {
			location.href = `./lobby.html`;
		} else {
			alert(data.message || 'チャットルームの削除に失敗しました。');
		}
	} catch (err) {
		console.error(err);
		alert('通信エラーが発生しました。');
	}
}

async function loadCurrentUser() {
	try {
		const response = await fetch(`${BASE_HTTP}/api/chat/user`, {
			method: 'GET',
			credentials: 'include'
		});
		if (!response.ok) return false;

		const user = await response.json();
		document.getElementById('loginUserName').textContent = user.username;
		
		return true;
	} catch (err) {

		console.error(err);
		return false;
	}
}

async function logout() {
	try {
		await fetch(`${BASE_HTTP}/api/chat/logout`, {
			method: 'GET',
			credentials: 'include'
		});
		
		await fetch(`${BASE_HTTP}/auth/logout`, {
			method: 'GET',
			credentials: 'include'
		});
		
	} catch (err) {
		console.error(err);
	}
	
	location.href = "/chat/";
}