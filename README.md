# Vot-2liceu — Anunțuri și notificări

Acest depozit era gol la momentul integrării. Arhiva proiectului principal Vot trebuie importată în rădăcina depozitului înainte ca site-ul complet să poată fi publicat.

## Funcții noi incluse
- anunțuri publice publicate din panoul de administrare;
- clopoțel de notificări cu număr de noutăți necitite;
- suport pentru link video și link audio în fiecare anunț;
- actualizare în timp real prin Supabase Realtime.

## Instalare
1. Rulează `supabase/announcements.sql` în Supabase SQL Editor.
2. Copiază `announcements.js` în rădăcina site-ului și include-l pe pagina principală după `config.js` și `concurs.js`.
3. Adaugă `admin-anunturi.html` în proiect și deschide-l din panoul ADMIN.
4. Activează Realtime pentru tabelul `public.announcements` din Supabase dacă nu este deja activ.

Nu pune niciodată cheia `service_role` în fișierele publice ale site-ului.

## Legătura cu paginile proiectului principal
În `<head>` din `index.html`, adaugă:

```html
<link rel="stylesheet" href="announcements.css">
```

Înainte de `</body>` din `index.html`, după încărcarea `config.js` și `concurs.js`, adaugă:

```html
<script src="announcements.js"></script>
```

În meniul din `admin.html`, adaugă un link către `admin-anunturi.html`:

```html
<a class="btn ghost" href="admin-anunturi.html">Anunțuri și notificări</a>
```

Pagina de administrare verifică sesiunea existentă și funcția `admin_whoami`; dacă nu ești conectat, te trimite înapoi la autentificarea ADMIN.
