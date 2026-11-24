const STATI = ["ARRIVATO", "ACCETTATO", "IN_LAVORAZIONE", "PRONTO", "RITIRATO"];

// ---------- FUNZIONI DI SUPPORTO ----------

// mostra un messaggio verde (ok) o rosso (errore) in alto
function mostraMessaggio(testoMessaggio, errore) {
    const p = document.getElementById("messaggio");
    p.textContent = testoMessaggio;
    if (errore) {
        p.className = "errore";
    } else {
        p.className = "ok";
    }
}

// trasforma un valore in testo sicuro; i valori vuoti diventano "-"
function testo(valore) {
    if (valore === null || valore === undefined || valore === "") {
        return "-";
    }
    return String(valore)
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;");
}

// IN_LAVORAZIONE -> "IN LAVORAZIONE" (solo per la visualizzazione)
function nomeStato(stato) {
    return stato.replace("_", " ");
}

// crea il menu a tendina colorato per cambiare lo stato
function menuStato(ingresso) {
    let html = '<select class="stato stato-' + ingresso.stato + '" onchange="cambiaStato(' + ingresso.id + ', this.value)">';
    for (const stato of STATI) {
        let selezionato = "";
        if (stato === ingresso.stato) {
            selezionato = " selected";
        }
        html += '<option value="' + stato + '"' + selezionato + ">" + nomeStato(stato) + "</option>";
    }
    html += "</select>";
    return html;
}

// riempie una tabella con l'elenco degli ingressi
// modificabile = true  -> lo stato ha il menu a tendina
// modificabile = false -> lo stato è una pillola colorata, non modificabile
function disegnaTabella(idTabella, ingressi, modificabile) {
    const corpo = document.querySelector("#" + idTabella + " tbody");
    corpo.innerHTML = "";

    if (ingressi.length === 0) {
        corpo.innerHTML = '<tr><td colspan="9">Nessun veicolo trovato</td></tr>';
        return;
    }

    for (const ingresso of ingressi) {
        const veicolo = ingresso.veicolo;
        const proprietario = veicolo.proprietario;

        let colonnaStato;
        if (modificabile) {
            colonnaStato = menuStato(ingresso);
        } else {
            colonnaStato = '<span class="stato stato-' + ingresso.stato + '">'
                + nomeStato(ingresso.stato) + "</span>";
        }

        corpo.innerHTML +=
            "<tr>" +
            "<td>" + testo(veicolo.targa) + "</td>" +
            "<td>" + testo(veicolo.marca) + " " + testo(veicolo.modello) + "</td>" +
            "<td>" + testo(proprietario.nome) + " " + testo(proprietario.cognome) + "</td>" +
            "<td>" + testo(proprietario.telefono) + "</td>" +
            "<td>" + testo(ingresso.dataIngresso) + "</td>" +
            "<td>" + colonnaStato + "</td>" +
            "<td>" + testo(ingresso.dataInizioLavorazione) + "</td>" +
            "<td>" + testo(ingresso.dataFineLavorazione) + "</td>" +
            "<td>" + testo(ingresso.dataRitiro) + "</td>" +
            "</tr>";
    }
}

// ---------- VEICOLI PRESENTI ----------

async function caricaPresenti() {
    const data = document.getElementById("dataPresenti").value;

    let url = "/veicoli/presenti";
    if (data !== "") {
        url = url + "?data=" + data;
    }

    const risposta = await fetch(url);
    if (!risposta.ok) {
        const errore = await risposta.json();
        mostraMessaggio(errore.errore, true);
        return;
    }

    const ingressi = await risposta.json();
    // il menu per cambiare stato ha senso solo per i veicoli di oggi
    disegnaTabella("tabellaPresenti", ingressi, data === "");
}

function mostraOggi() {
    document.getElementById("dataPresenti").value = "";
    caricaPresenti();
}

// ---------- NUOVO VEICOLO ----------

document.getElementById("formVeicolo").addEventListener("submit", async function (evento) {
    evento.preventDefault();

    const dati = {
        targa: document.getElementById("targa").value,
        marca: document.getElementById("marca").value,
        modello: document.getElementById("modello").value,
        nome: document.getElementById("nome").value,
        cognome: document.getElementById("cognome").value,
        telefono: document.getElementById("telefono").value,
        email: document.getElementById("email").value
    };

    const risposta = await fetch("/veicoli", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(dati)
    });
    const esito = await risposta.json();

    if (risposta.ok) {
        mostraMessaggio(esito.messaggio, false);
        evento.target.reset();
        caricaPresenti();
    } else {
        mostraMessaggio(esito.errore, true);
    }
});

// ---------- CAMBIO STATO ----------

async function cambiaStato(id, nuovoStato) {
    const risposta = await fetch("/ingressi/" + id + "/stato", {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ stato: nuovoStato })
    });
    const esito = await risposta.json();

    if (risposta.ok) {
        mostraMessaggio(esito.messaggio, false);
    } else {
        mostraMessaggio(esito.errore, true);
    }
    caricaPresenti();
}

// ---------- STORICO ----------

async function cercaStorico() {
    const targa = document.getElementById("targaStorico").value.trim();
    if (targa === "") {
        mostraMessaggio("Inserisci una targa", true);
        return;
    }

    const risposta = await fetch("/veicoli/" + encodeURIComponent(targa) + "/storico");
    const ingressi = await risposta.json();
    disegnaTabella("tabellaStorico", ingressi, false);
}

//  AVVIO

// quando la pagina si apre, carico subito i veicoli presenti
caricaPresenti();