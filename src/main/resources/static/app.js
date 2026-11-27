let isAdmin = false;
let isClosed = false;
let allMatches = [];
let selectedRound = 1;

const jsonHeaders = { "Content-Type": "application/json" };

// ---------- Cargar datos de la API ----------

async function loadSession() {
    const response = await fetch("/session");
    isAdmin = await response.json();
}

async function loadSchedule() {
    const response = await fetch("/matches");
    const matches = await response.json();
    isClosed = matches.length > 0;
    allMatches = matches;
    showSchedule();
    buildPrintReport();
}

async function loadTeams() {
    const response = await fetch("/teams");
    const teams = await response.json();
    showTeams(teams);
}

async function refresh() {
    await loadSession();
    await loadSchedule();
    await loadTeams();
    updateScreen();
}

// ---------- Mostrar datos ----------

function showMessage(text, ok) {
    const box = document.getElementById("message");
    box.textContent = text;
    box.className = ok ? "message ok" : "message error";
}

function setVisible(id, visible) {
    const element = document.getElementById(id);
    if (element === null) {
        return;
    }
    element.classList.toggle("hidden", !visible);
}

function updateScreen() {
    const bar = document.getElementById("session-bar");
    bar.innerHTML = "";

    if (isAdmin) {
        const text = document.createElement("span");
        text.textContent = "Modo administrador";
        const logoutButton = document.createElement("button");
        logoutButton.textContent = "Cerrar sesión";
        logoutButton.onclick = logout;
        bar.appendChild(text);
        bar.appendChild(logoutButton);
    } else {
        const loginButton = document.createElement("button");
        loginButton.textContent = "Ingresar como administrador";
        loginButton.onclick = showLogin;
        bar.appendChild(loginButton);
    }

    setVisible("register-section", !isAdmin && !isClosed);
    setVisible("admin-section", isAdmin && !isClosed);
    setVisible("closed-note", isClosed);
    setVisible("pdf-button", allMatches.length > 0);
    if (isAdmin) {
        setVisible("login-section", false);
    }
}

function showTeams(teams) {
    document.getElementById("teams-title").textContent =
        "Equipos inscritos (" + teams.length + " de 16)";

    const body = document.getElementById("teams-body");
    body.innerHTML = "";

    for (const team of teams) {
        const row = document.createElement("tr");

        const idCell = document.createElement("td");
        idCell.textContent = team.id;
        row.appendChild(idCell);

        const nameCell = document.createElement("td");
        if (isAdmin && !isClosed) {
            const editBox = document.createElement("div");
            editBox.className = "team-edit";

            const input = document.createElement("input");
            input.type = "text";
            input.value = team.name;

            const saveButton = document.createElement("button");
            saveButton.textContent = "Guardar";
            saveButton.onclick = function () {
                updateTeam(team.id, input.value);
            };

            const deleteButton = document.createElement("button");
            deleteButton.textContent = "Eliminar";
            deleteButton.className = "danger";
            deleteButton.onclick = function () {
                deleteTeam(team.id);
            };

            editBox.appendChild(input);
            editBox.appendChild(saveButton);
            editBox.appendChild(deleteButton);
            nameCell.appendChild(editBox);
        } else {
            nameCell.textContent = team.name;
        }
        row.appendChild(nameCell);

        body.appendChild(row);
    }
}

// ---------- Calendario con pestañas ----------

function formatDate(isoDate) {
    const parts = isoDate.split("-");
    return parts[2] + "/" + parts[1] + "/" + parts[0];
}

function addUnique(list, value) {
    if (!list.includes(value)) {
        list.push(value);
    }
}

function showSchedule() {
    const container = document.getElementById("schedule");
    container.innerHTML = "";

    if (allMatches.length === 0) {
        const empty = document.createElement("p");
        empty.className = "empty";
        empty.textContent = "Aún no se ha generado el calendario.";
        container.appendChild(empty);
        return;
    }

    // Lista de fechas y de equipos que aparecen en el calendario
    const rounds = [];
    const allNames = [];
    for (const match of allMatches) {
        addUnique(rounds, match.round);
        addUnique(allNames, match.team1.name);
        addUnique(allNames, match.team2.name);
    }
    if (!rounds.includes(selectedRound)) {
        selectedRound = rounds[0];
    }

    // Pestañas
    const tabs = document.createElement("div");
    tabs.className = "tabs";
    for (const round of rounds) {
        const tab = document.createElement("button");
        tab.textContent = "Fecha " + round;
        tab.className = round === selectedRound ? "tab active" : "tab";
        tab.onclick = function () {
            selectedRound = round;
            showSchedule();
        };
        tabs.appendChild(tab);
    }
    container.appendChild(tabs);

    // Partidos de la fecha seleccionada
    const roundMatches = [];
    const playing = [];
    for (const match of allMatches) {
        if (match.round === selectedRound) {
            roundMatches.push(match);
            addUnique(playing, match.team1.name);
            addUnique(playing, match.team2.name);
        }
    }

    const title = document.createElement("h3");
    title.className = "round-title";
    title.textContent = "Domingo " + formatDate(roundMatches[0].matchDate);
    container.appendChild(title);

    const table = document.createElement("table");
    const header = table.insertRow();
    header.innerHTML = "<th>Hora</th><th>Partido</th>";

    for (const match of roundMatches) {
        const row = table.insertRow();

        const timeCell = row.insertCell();
        timeCell.className = "time";
        timeCell.textContent = match.matchTime.substring(0, 5);

        const matchCell = row.insertCell();
        const team1 = document.createElement("span");
        team1.textContent = match.team1.name;
        const vs = document.createElement("span");
        vs.className = "vs";
        vs.textContent = "vs";
        const team2 = document.createElement("span");
        team2.textContent = match.team2.name;
        matchCell.appendChild(team1);
        matchCell.appendChild(vs);
        matchCell.appendChild(team2);
    }
    container.appendChild(table);

    // Equipo que descansa (solo si los equipos son impares)
    const resting = [];
    for (const name of allNames) {
        if (!playing.includes(name)) {
            resting.push(name);
        }
    }
    if (resting.length > 0) {
        const note = document.createElement("p");
        note.className = "resting";
        note.textContent = "Descansa: " + resting.join(", ");
        container.appendChild(note);
    }
}

// ---------- Acciones del usuario ----------

async function addTeam() {
    const name = document.getElementById("team-name").value;
    const response = await fetch("/teams", {
        method: "POST",
        headers: jsonHeaders,
        body: JSON.stringify({ name: name })
    });
    showMessage(await response.text(), response.ok);
    document.getElementById("team-name").value = "";
    await loadTeams();
}

async function updateTeam(id, name) {
    const response = await fetch("/teams/" + id, {
        method: "PUT",
        headers: jsonHeaders,
        body: JSON.stringify({ name: name })
    });
    showMessage(await response.text(), response.ok);
    await loadTeams();
}

async function deleteTeam(id) {
    if (!confirm("¿Eliminar este equipo?")) {
        return;
    }
    const response = await fetch("/teams/" + id, { method: "DELETE" });
    showMessage(await response.text(), response.ok);
    await loadTeams();
}

async function closeRegistration() {
    const date = document.getElementById("first-sunday").value;
    const response = await fetch("/matches/close-registration", {
        method: "POST",
        headers: jsonHeaders,
        body: JSON.stringify({ date: date === "" ? null : date })
    });
    showMessage(await response.text(), response.ok);
    await refresh();
}

function showLogin() {
    setVisible("login-section", true);
}

function hideLogin() {
    setVisible("login-section", false);
}

async function login() {
    const password = document.getElementById("password").value;
    const response = await fetch("/login", {
        method: "POST",
        headers: jsonHeaders,
        body: JSON.stringify({ password: password })
    });
    showMessage(await response.text(), response.ok);
    if (response.ok) {
        document.getElementById("password").value = "";
        await refresh();
    }
}

async function logout() {
    await fetch("/logout", { method: "POST" });
    showMessage("Sesión cerrada.", true);
    await refresh();
}

// ---------- Informe para imprimir (PDF) ----------

function printSchedule() {
    const oldTitle = document.title;
    document.title = "F7League - Calendario de partidos";
    window.print();
    document.title = oldTitle;
}

function buildPrintReport() {
    const area = document.getElementById("print-area");
    if (area === null) {
        return;
    }
    area.innerHTML = "";

    if (allMatches.length === 0) {
        return;
    }

    // Fechas y equipos que aparecen en el calendario
    const rounds = [];
    const allNames = [];
    for (const match of allMatches) {
        addUnique(rounds, match.round);
        addUnique(allNames, match.team1.name);
        addUnique(allNames, match.team2.name);
    }

    // Encabezado con logo
    const head = document.createElement("div");
    head.className = "print-head";

    const logo = document.createElement("img");
    logo.src = "logo.png";
    logo.alt = "Logo de F7League";
    logo.className = "print-logo";

    const titles = document.createElement("div");
    const title = document.createElement("h1");
    title.textContent = "F7League";
    const subtitle = document.createElement("p");
    subtitle.textContent = "Calendario de partidos - Liga de fútbol 7";
    titles.appendChild(title);
    titles.appendChild(subtitle);

    head.appendChild(logo);
    head.appendChild(titles);
    area.appendChild(head);

    // Resumen
    const firstDate = allMatches[0].matchDate;
    const lastDate = allMatches[allMatches.length - 1].matchDate;
    const summary = document.createElement("p");
    summary.className = "print-summary";
    summary.textContent = "Primer domingo: " + formatDate(firstDate)
        + " | Último domingo: " + formatDate(lastDate)
        + " | Equipos: " + allNames.length
        + " | Fechas: " + rounds.length
        + " | Partidos: " + allMatches.length
        + " | Generado el " + new Date().toLocaleDateString("es-CO");
    area.appendChild(summary);

    // Una tabla por cada fecha
    for (const round of rounds) {
        const block = document.createElement("div");
        block.className = "print-round";

        const roundMatches = [];
        const playing = [];
        for (const match of allMatches) {
            if (match.round === round) {
                roundMatches.push(match);
                addUnique(playing, match.team1.name);
                addUnique(playing, match.team2.name);
            }
        }

        const roundTitle = document.createElement("h3");
        roundTitle.textContent = "Fecha " + round + " - Domingo " + formatDate(roundMatches[0].matchDate);
        block.appendChild(roundTitle);

        const table = document.createElement("table");
        const header = table.insertRow();
        header.innerHTML = "<th>Hora</th><th>Partido</th>";
        for (const match of roundMatches) {
            const row = table.insertRow();
            row.insertCell().textContent = match.matchTime.substring(0, 5);
            row.insertCell().textContent = match.team1.name + " vs " + match.team2.name;
        }
        block.appendChild(table);

        const resting = [];
        for (const name of allNames) {
            if (!playing.includes(name)) {
                resting.push(name);
            }
        }
        if (resting.length > 0) {
            const note = document.createElement("p");
            note.className = "resting";
            note.textContent = "Descansa: " + resting.join(", ");
            block.appendChild(note);
        }

        area.appendChild(block);
    }
}
refresh();