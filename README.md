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