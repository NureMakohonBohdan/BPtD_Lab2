const BASE_URL = "/api/rsa";

let serverE = null;
let serverN = null;

// Швидке піднесення до степеня за модулем (BigInt)
function modPow(base, exponent, modulus) {
    base = base % modulus;
    let result = 1n;
    let e = exponent;

    while (e > 0n) {
        if ((e & 1n) === 1n) {
            result = (result * base) % modulus;
        }
        e >>= 1n;
        base = (base * base) % modulus;
    }
    return result;
}

// Шифрування одного коду символу
function rsaEncryptNumber(m, e, n) {
    return modPow(m, e, n);
}

// Шифрування всього рядка в послідовність чисел "c1 c2 c3 ..."
function encryptString(text, e, n) {
    const codes = Array.from(text).map(ch => BigInt(ch.charCodeAt(0)));
    const encrypted = codes.map(m => rsaEncryptNumber(m, e, n));
    return encrypted.join(" ");
}

// (а) Отримати відкритий ключ сервера
async function loadServerPublicKey() {
    const infoDiv = document.getElementById("serverKeyInfo");
    infoDiv.textContent = "Завантажуємо ключ...";

    try {
        const resp = await fetch(BASE_URL + "/public");
        const data = await resp.json();

        serverE = BigInt(data.e);
        serverN = BigInt(data.n);

        infoDiv.textContent = "Отримано відкритий ключ сервера: e = "
            + data.e + ", n = " + data.n;
    } catch (err) {
        infoDiv.textContent = "Помилка отримання ключа: " + err;
    }
}

// (б) Зашифрувати текст і відправити на сервер, отримати відповідь
async function sendEncryptedMessageToServer() {
    const message = document.getElementById("messageInput").value;
    const responseArea = document.getElementById("serverResponse");

    if (!serverE || !serverN) {
        alert("натисни 'Отримати відкритий ключ сервера'");
        return;
    }
    if (!message) {
        alert("Введи повідомлення");
        return;
    }

    // шифруємо текст відкритим ключем сервера
    const cipher = encryptString(message, serverE, serverN);

    try {
        const resp = await fetch(BASE_URL + "/message", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ cipher: cipher })
        });

        const text = await resp.text();
        responseArea.value = text;
    } catch (err) {
        responseArea.value = "Помилка: " + err;
    }
}

// Прив'язуємо обробники до кнопок
window.addEventListener("DOMContentLoaded", () => {
    document
        .getElementById("btnLoadServerKey")
        .addEventListener("click", loadServerPublicKey);

    document
        .getElementById("btnSendEncrypted")
        .addEventListener("click", sendEncryptedMessageToServer);
});
