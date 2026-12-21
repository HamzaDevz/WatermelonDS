# Compatibilité Odin 3 : WatermelonDS (DS)

Notre propre liste de compatibilité, tenue d'après nos tests sur l'AYN Odin 3 (Snapdragon 8 Elite, Adreno 830) avec notre build de la branche `odin3`. Chaque test met à jour la ligne du jeu : statut, mesure, date et commit testé. Amont : https://github.com/SapphireRhodonite/WatermelonDS

## Échelle

| Statut | Sens |
|---|---|
| 🟢 Parfait | vu en partie, plein régime, aucun défaut vu |
| 🔵 Jouable | vu en partie, défauts mineurs |
| 🟡 Problèmes | vu en partie, défauts gênants (fps, graphismes, son) |
| 🟠 Menus/intro | démarre, pas encore vu en partie |
| 🔴 Ne marche pas | crash, écran noir ou blocage |
| ⚪ Non testé | présent sur la console, jamais lancé |

## Comment on teste

Labo commun `odin3-lab` (VM ARM64 pages 4 Ko + profil Vulkan de l'Adreno 830) pour le CPU et la logique, puis l'Odin 3 par adb pour le GPU, les fps et la chauffe.

## Jeux

| Jeu | Statut | Vu jusqu'à | Mesure | Notes | Testé le | Build |
|---|---|---|---|---|---|---|
| Crash of the Titans (France) | 🟢 | premier niveau (tutoriel de Cortex), 30 s en jeu après menus et cinématique | 16x Vulkan (4096x3072) : 60 fps, 0 frame perdue, GPU 3D 6,4 ms/frame, CPU rendu 2,1 ms ; 1x logiciel : 60 fps, 0 frame perdue ; après la fusion amont du 2026-12-12 : 60 fps sur 16 fenêtres, titre puis écran des commandes | captures identiques à la VM du labo (même contenu, léger décalage d'animation) ; son non vérifié | 2026-12-12 | odin3 917021a8 |
| Final Fantasy IV (France) | 🟢 | cinématiques 3D d'ouverture (aéronef des Red Wings, Cecil), 2 min 10 après « Nouvelle partie » | 16x Vulkan (4096x3072) : 58-61 fps, 0 frame perdue, GPU 3D 6-12 ms/frame (p95 ≤ 13 ms), CPU rendu 1-8 ms ; 1x logiciel : 60 fps, 0 frame perdue | captures 1x identiques à la VM du labo (DSSIM moyen 0,011) ; texte en anglais (langue du firmware) ; son non vérifié | 2026-10-22 | odin3 65637d5 |
| Dragon Quest IX : Les Sentinelles du Firmament (France) | 🟢 | Chutes de l'Ange en 3D (premières quêtes du gardien), 4 min après le lancement d'une nouvelle partie | 16x Vulkan (4096x3072) avec la résolution dynamique (DRS, active par défaut) : 60 fps, 0 frame perdue, le ciel nuageux du prologue rendu en 8x pendant 14 s puis retour en 16x ; sans DRS ce ciel tombe à 41 fps (25 fps sur le dock, GPU 3D 22,6 ms/frame, translucidité plein écran) ; Chutes de l'Ange GPU 3D 9-12 ms/frame ; 1x logiciel : 60 fps, 0 frame perdue | captures 1x identiques à la VM du labo (DSSIM moyen 0,0045) ; sur le dock HDMI 4K, 55-58 fps par moments aux Chutes de l'Ange, avec ou sans DRS (SurfaceFlinger) ; 3D sur l'écran du bas ; texte en anglais (langue du firmware) ; son non vérifié | 2026-10-28 | odin3 c6861b7 |
| Mario Kart DS (France) | 🟠 | démo d'attraction (courses de l'IA), 75 s après le lancement | OpenGL 8x : 60,0 fps, 0 image lente sur 30 s ; Vulkan 8x : 59,3 fps, 1,3 % lentes ; Vulkan 16x : 58,7 fps, 1,0 %, à-coups de 108 à 125 ms ; melonDS officiel 2.0.1 (OpenGL 8x) : 59,2 fps, 1,4 % | image sur la télé identique à l'officiel ; son actif ; .sav de 256 Ko à côté de la ROM intacte | 2026-12-12 | 917021a8 |
| New Super Mario Bros. (France) | 🟠 | écran-titre | OpenGL 8x : 60,0 fps, 0 image lente ; Vulkan 8x : 59,8 fps, 0,3 % ; Vulkan 16x : 59,5 fps, 0,6 %, à-coups de 92 à 133 ms ; officiel : 60,0 fps, 0,1 % | image identique à l'officiel ; son actif | 2026-12-12 | 917021a8 |
| Super Mario 64 DS (Europe) | 🟠 | intro | OpenGL 8x : 60,0 fps, 0,1 % lentes ; Vulkan 8x : 60,0 fps, 0 % ; Vulkan 16x : 59,1 fps, 0,4 %, à-coup de 125 ms ; officiel : 60,0 fps, 0,2 % | son actif | 2026-12-12 | 917021a8 |
| Phoenix Wright : Ace Attorney : Trials and Tribulations (E) | 🟠 | écran-titre | lancé par ES-DE (URI SAF du dossier ROMs/nds), OpenGL 8x | Select+Start (manette Odin et manette Xbox) ramène ES-DE, état auto `.ml0` écrit à côté de la ROM et repris à la relance ; Select seul et Start seul restent en jeu ; .sav lue à côté de la ROM | 2026-12-12 | b54eb4d3 |
| The Legend of Zelda : Phantom Hourglass | 🔵 | marche libre sur la plage d'Outset tout au stick, menus et saisie du nom au stylet | stylet + marche manette vérifiés sur la console (course mesurée à droite, à gauche et en haut par captures avant/pendant/après, arrêts nets au centre) ; allure selon l'inclinaison non mesurée ; performance non mesurée | jeu 100 % tactile rendu jouable à la manette : mode stylet (R3 bascule, stick droit = curseur, X = plume, glisser = tracé) + stick gauche = marche continue (stylet maintenu au point visé) ; `.ml0` : la sauvegarde de la veille a bien été reprise ce matin (reprise sur la saisie du nom), celle de la sortie 10:11 pas encore rouverte ; sauvegardée dans files/saves de l'app en lancement file://, pas à côté de la ROM ; Select+Start ferme proprement vers ES-DE | 2026-12-20 | 66c1ff9a |
| The Legend of Zelda : Spirit Tracks | ⚪ | jamais lancé | — | dump sain : taille déclarée dans l'en-tête NDS (0x059de0bc) égale à la taille du fichier, nom et éditeur lisibles ; puissance de deux non requise — à lancer ; version jouable aux boutons : entrée « (manette) » ci-dessous | 2026-12-20 | — |
| The Legend of Zelda : Phantom Hourglass (manette) | 🔵 | reprise de la save d'origine, plage de l'île de Mercay avec Ciela, marche libre | croix mesurée sur la console : gauche puis bas, Link se déplace et la caméra suit (captures avant/après) ; dialogues passés au bouton ; coup d'épée non testé (épée pas encore obtenue à ce stade) ; performance non mesurée | ROM patchée « contrôles boutons » swyfter v2.1.84 (sortie SHA-1 8915d99d…), entrée ES-DE séparée « … (manette) » pour garder intactes la ROM et la save d'origine ; save de test = copie de la save d'origine sous le nom (MANETTE) ; écran « Touch the screen » et choix de fichier encore au tactile | 2026-12-21 | 71c6a406 + modifs stylet non commitées |
| The Legend of Zelda : Spirit Tracks (manette) | 🔵 | nouvelle partie jusqu'à la chambre de Link, marche libre | croix mesurée sur la console : Link marche à gauche et en bas, roulade avec A DS (B Xbox) pendant la course vue sur capture ; dialogues et menus de départ au tactile ; épée, combats et train non testés ; performance non mesurée | build StraDaMa assemblé avec armips sur notre dump (overlays 0/17/24/93, contrôle ndspy), entrée ES-DE séparée « … (manette) » ; `.cht` d0k3 rangé dans odin3-lab mais pas poussé sur la console | 2026-12-21 | 71c6a406 + modifs stylet non commitées |

## Stylet manette (jeux 100 % tactile : les Zelda DS et consorts)

- Bascule par **clic du stick droit** (R3), tap par **X**, curseur = **stick droit**, vitesse 300 px/s avec deadzone 0,2, pastille rouge posée sur l'écran tactile (y compris la moitié basse du panneau hybride) ; sortie de mode stylet = R3 à nouveau. Les touches et axes empruntés sont relâchés à la bascule.
- **Stick gauche = marche continue** en mode stylet (spécifique Phantom Hourglass et jeux où maintenir le stylet fait courir Link) : le stylet est maintenu au point centre + direction × rayon (24..88 px, deadzone radiale 0,2) ; relâcher le stick l'arrête net. X pendant la marche (ou moins de 34 ms après l'arrêt) : la marche se lève et le tap part après une pause stylet levé de 34 ms (le jeu doit voir le stylet se lever). Mesuré sur la plage d'Outset : course à droite, à gauche et en haut, arrêts nets ; allure selon l'inclinaison non mesurée ; coup d'épée parasite non observé au départ et en tenant, rotation du stick en bord de course et X sur un ennemi pendant la marche non mesurés sur la console (couverts par les seuls tests JVM).
- La manette interne de l'Odin 3 arrive comme un périphérique virtuel « Xbox Wireless Controller » : stick droit = MotionEvent **AXIS_Z/AXIS_RZ (11/14)**, stick gauche = **AXIS_X/AXIS_Y**, clic droit = keycode **107** (BTN_THUMBR noyau 318 ; SELECT=314, START=315 côté noyau). Le choix d'axes est journalisé : « Stylus stick for device N: axis=11/14 ».
- Envoi brut pour tests scriptés sur ce pad : `sendevent <event> 1 318 1` (R3), `3 0`/`3 1` (stick gauche), `3 2`/`3 5` (stick droit), `1 307` (X).
- Les menus du jeu (sac, carte) restent tactiles : y pousser le stick gauche pose le stylet sur ce qui s'y trouve, comme un doigt. Les menus se font au stylet manuel (X + stick droit).
