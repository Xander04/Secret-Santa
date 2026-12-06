var index = 0;
var gifts = [];
var hidden = true;

 const sleep = (delay) => new Promise((resolve) => setTimeout(resolve, delay))

function updateCard(sender, reciever, description) {
    if (index >= gifts.length) {
        const urlParams = new URLSearchParams(window.location.search);
        console.log(urlParams.toString());
        const url = '/Dashboard?' + urlParams.toString().replace("=","");
        window.location.replace(url)
        return;
    }
    document.getElementById("name_to").textContent = "To: " +  gifts[index]["RecipientName"];
    document.getElementById("name_from").textContent = "Secret Santa";
    document.getElementById("name_from").className = "hidden";
    document.getElementById("description").textContent = gifts[index]["GiftDescription"];

    hidden = true;
    Animation();
}

async function revealSender() {
    var button = document.getElementById('name_from');
    button.style.animationName = "fade-out";
    button.style.opacity = 0;
    hidden = false;
    await sleep(500);
    button.textContent = gifts[index]["SenderName"];
    button.className = "shown";
    button.style.transform='rotate('+0+'deg)'; 
    button.style.opacity = 0;
    button.style.animationName = "fade-in";
    button.style.opacity = 1;    
    
}

var animationId = 0;

async function Animation() {
    const myId = ++animationId;
    var button = document.getElementById('name_from');
    while (hidden && myId === animationId) {
        button.style.transform = 'rotate(-5deg)';
        await sleep(1000);
        if (!(hidden && myId === animationId)) break;
        button.style.transform = 'rotate(5deg)';
        await sleep(1000);
    }
    if (myId === animationId) button.style.transform = 'rotate(0deg)';
}

function next() {
    index++;
    updateCard();
}

function main(id) {
    console.log("get presentation data");
    var req = new XMLHttpRequest();
    req.open('GET', "/presentation-data?" + id, true);
    req.onload = function() {
        if (req.status !== 200) {
            console.error("Failed to load presentation data: " + req.status);
            return;
        }
        gifts = JSON.parse(req.responseText);
        console.log(gifts);

        updateCard();
    };
    req.send(null);
}