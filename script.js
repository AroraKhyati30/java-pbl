setTimeout(() => {
    document.getElementById("splash").classList.remove("active");
    document.getElementById("login").classList.add("active");
}, 2000);

function goToContacts() {
    document.querySelectorAll(".screen").forEach(s => s.classList.remove("active"));
    document.getElementById("contacts").classList.add("active");
}

function openChat(name) {
    document.querySelectorAll(".screen").forEach(s => s.classList.remove("active"));
    document.getElementById("chat").classList.add("active");
    document.getElementById("chatName").innerText = name;
}

function sendMessage() {
    let input = document.getElementById("msgInput");
    let messageText = input.value.trim();

    if (messageText !== "") {
        let msgDiv = document.createElement("div");
        msgDiv.classList.add("message", "sent");
        msgDiv.innerText = messageText;

        document.getElementById("messages").appendChild(msgDiv);
        input.value = "";
    }
}
