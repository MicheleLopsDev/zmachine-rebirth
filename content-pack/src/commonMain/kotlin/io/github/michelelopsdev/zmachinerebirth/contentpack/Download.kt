package io.github.michelelopsdev.zmachinerebirth.contentpack

// Scarica un file da Internet e restituisce i suoi byte, oppure null se qualcosa va storto
// (niente rete, indirizzo sbagliato, file troppo grande). Blocca finché ha finito: va chiamata
// fuori dal thread dell'interfaccia.
expect fun downloadFile(url: String): ByteArray?

// I pacchetti di traduzione pesano qualche centinaio di KB: oltre questo limite qualcosa non va.
const val MAX_DOWNLOAD_SIZE = 10 * 1024 * 1024
