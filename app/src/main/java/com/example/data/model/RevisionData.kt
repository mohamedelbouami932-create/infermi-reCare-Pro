package com.example.data.model

enum class QuizCategory(val labelFr: String) {
    TOUS("Tous"),
    SOINS_DE_BASE("Soins de base"),
    PARAMETRES_VITAUX("Paramètres"),
    PATHOLOGIES("Pathologies"),
    MEDICAMENTS("Médicaments"),
    CALCULS("Calculs")
}

data class QuizQuestion(
    val id: String,
    val category: QuizCategory,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

enum class FlashcardCategory(val labelFr: String) {
    TOUS("Tous"),
    TUBES("Tubes"),
    NORMES_BIO("Normes Bio"),
    ANTIDOTES("Antidotes"),
    ABREVIATIONS("Abréviations")
}

data class RevisionFlashcard(
    val id: String,
    val category: FlashcardCategory,
    val frontTitle: String,
    val frontHint: String,
    val backAnswer: String,
    val backDetail: String
)

object RevisionCatalog {
    val quizQuestions: List<QuizQuestion> = listOf(
        // --- SOINS DE BASE ---
        QuizQuestion(
            id = "qcm_1",
            category = QuizCategory.SOINS_DE_BASE,
            question = "Quel tube de prélèvement doit être rempli EN PREMIER après les flacons d'hémocultures ?",
            options = listOf(
                "Tube Violet (EDTA)",
                "Tube Bleu (Citrate)",
                "Tube Gris (Fluorure)",
                "Tube Vert (Héparine)"
            ),
            correctIndex = 1,
            explanation = "B3d l'hémocultures, darori nbddaw b Tube Bleu (TP/INR, TCA) bach ma yt-contamina-ch b potassium dyal EDTA."
        ),
        QuizQuestion(
            id = "qcm_2",
            category = QuizCategory.SOINS_DE_BASE,
            question = "Quelle est la durée recommandée d'une friction hydro-alcoolique (SHA) sur mains sèches ?",
            options = listOf(
                "5 à 10 secondes",
                "20 à 30 secondes",
                "2 minutes",
                "5 minutes"
            ),
            correctIndex = 1,
            explanation = "La friction SHA kadouz 20 à 30 secondes 7tta y-nchfo l-yddin kamlin. Lavage simple b savon : 40 à 60 secondes."
        ),
        QuizQuestion(
            id = "qcm_3",
            category = QuizCategory.SOINS_DE_BASE,
            question = "Quelle est la conduite immédiate devant une rougeur persistante ne blanchissant pas à la pression (escarre stade 1) ?",
            options = listOf(
                "Masser vigoureusement avec de l'alcool",
                "Percer la peau",
                "Décharger la zone d'appui sans masser",
                "Ne rien faire"
            ),
            correctIndex = 2,
            explanation = "Escarre stade 1 = khassna n-hyydo d-daght (décharger la zone). Mamnou3 massage 9awi hit kay-zid y-9t3 l-microcirculation."
        ),
        QuizQuestion(
            id = "qcm_4",
            category = QuizCategory.SOINS_DE_BASE,
            question = "Quel angle d'aiguille utilise-t-on pour une injection intramusculaire (IM) ?",
            options = listOf(
                "10° à 15°",
                "30°",
                "45°",
                "90°"
            ),
            correctIndex = 3,
            explanation = "L'injection IM kat-tdar b 90° (quart supéro-externe dyal l-fessa, deltoïde ola cuisse). ID = 10–15°, IV = 15–30°."
        ),
        // --- PARAMETRES VITAUX ---
        QuizQuestion(
            id = "qcm_5",
            category = QuizCategory.PARAMETRES_VITAUX,
            question = "Quelle est la fréquence respiratoire (FR) normale chez un adulte au repos ?",
            options = listOf(
                "6 à 10 cycles/min",
                "12 à 20 cycles/min",
                "25 à 35 cycles/min",
                "40 à 50 cycles/min"
            ),
            correctIndex = 1,
            explanation = "FR normale 3nd l'adulte hiya 12 à 20 cycles/min. Ktr mn 20 = polypnée, 9l mn 12 = bradypnée."
        ),
        QuizQuestion(
            id = "qcm_6",
            category = QuizCategory.PARAMETRES_VITAUX,
            question = "À partir de quel seuil parle-t-on d'oligurie sur 24 heures chez l'adulte ?",
            options = listOf(
                "< 1 500 mL / 24h",
                "< 1 000 mL / 24h",
                "< 500 mL / 24h",
                "< 100 mL / 24h"
            ),
            correctIndex = 2,
            explanation = "Oligurie = < 500 mL/24h. Anurie = < 100 mL/24h. Diurèse normale = 800 à 1 500 mL/24h."
        ),
        QuizQuestion(
            id = "qcm_7",
            category = QuizCategory.PARAMETRES_VITAUX,
            question = "Chez un patient BPCO connu, quelle est généralement la cible de SpO₂ prescrite ?",
            options = listOf(
                "80 – 84 %",
                "88 – 92 %",
                "96 – 100 %",
                "100 % strict"
            ),
            correctIndex = 1,
            explanation = "3nd l-BPCO, la cible hiya 88–92% (dimma 7sb PM) hit bzaf dyal l'O₂ y9dr y-dir hypercapnie ou dépression respiratoire."
        ),
        QuizQuestion(
            id = "qcm_8",
            category = QuizCategory.PARAMETRES_VITAUX,
            question = "Pourquoi ne doit-on jamais prendre le pouls radial avec le pouce ?",
            options = listOf(
                "Le pouce est trop froid",
                "Le pouce possède sa propre artère pulsatile",
                "La peau du pouce est trop fine",
                "Cela fait baisser la TA"
            ),
            correctIndex = 1,
            explanation = "L'sba3 l-kbir (pouce) fih artère dyalo, momkin t-ghlt w t-7sb pouls dyalk f blast pouls dyal l-patient. Dima index + majeur."
        ),
        // --- PATHOLOGIES ---
        QuizQuestion(
            id = "qcm_9",
            category = QuizCategory.PATHOLOGIES,
            question = "Devant une douleur thoracique aiguë constrictive irradiant dans le bras gauche, quel est le premier réflexe ?",
            options = listOf(
                "Donner un antipyrétique et attendre",
                "Mettre au repos, prendre les constantes, faire un ECG et alerter le médecin",
                "Faire marcher le patient",
                "Donner un verre d'eau sucrée"
            ),
            correctIndex = 1,
            explanation = "Douleur thoracique = urgence vitale (suspicion SCA/infarctus) : repos strict, TA/FC/SpO₂, ECG rapide w alerté médecin f l-blassa."
        ),
        QuizQuestion(
            id = "qcm_10",
            category = QuizCategory.PATHOLOGIES,
            question = "Quel examen doit être réalisé IMMÉDIATEMENT devant tout trouble brutal de la conscience ou déficit moteur ?",
            options = listOf(
                "Radiographie du genou",
                "Glycémie capillaire (Dextro)",
                "Bandelette urinaire",
                "Pesée du patient"
            ),
            correctIndex = 1,
            explanation = "Dima l'hypoglycémie t9dr t-dir nafs l-3alamat dyal AVC ola coma. Dakchi 3lach glycémie capillaire hiya l-gste l-awal."
        ),
        QuizQuestion(
            id = "qcm_11",
            category = QuizCategory.PATHOLOGIES,
            question = "Quelle position installe-t-on en priorité chez un patient en Œdème Aigu du Poumon (OAP) ?",
            options = listOf(
                "Décubitus dorsal à plat",
                "Position Trendelenburg (pieds en l'air)",
                "Position assise, jambes pendantes",
                "Décubitus ventral"
            ),
            correctIndex = 2,
            explanation = "F OAP, n-gllso l-patient assis w rjlih m-dlyin (jambes pendantes) bach y-n9s retour veineux l-9lb w l-ri2a."
        ),
        // --- MEDICAMENTS ---
        QuizQuestion(
            id = "qcm_12",
            category = QuizCategory.MEDICAMENTS,
            question = "Quel est l'antidote spécifique d'un surdosage en AVK (Sintrom) ?",
            options = listOf(
                "Naloxone",
                "Vitamine K₁",
                "N-acétylcystéine",
                "Sulfate de protamine"
            ),
            correctIndex = 1,
            explanation = "AVK (anti-vitamine K) -> l'antidote dyalha howa Vitamine K₁. N-acétylcystéine = Paracétamol. Naloxone = Morphine."
        ),
        QuizQuestion(
            id = "qcm_13",
            category = QuizCategory.MEDICAMENTS,
            question = "Quelle précaution essentielle respecte-t-on avec une seringue pré-remplie d'HBPM (Lovenox) ?",
            options = listOf(
                "Purger la bulle d'air et masser fort",
                "Ne pas purger la bulle d'air et ne pas masser après",
                "Injecter uniquement en IM",
                "Réchauffer la seringue"
            ),
            correctIndex = 1,
            explanation = "Ma t-purgich la bulle d'air (katchd la dose kamla) w ma t-massich b3d l'injection SC bach ma y-dirch hématome."
        ),
        QuizQuestion(
            id = "qcm_14",
            category = QuizCategory.MEDICAMENTS,
            question = "Quel électrolyte doit-on particulièrement surveiller sous traitement par Furosémide (Lasilix) ?",
            options = listOf(
                "Calcium",
                "Potassium (K⁺)",
                "Fer sérique",
                "Magnésium uniquement"
            ),
            correctIndex = 1,
            explanation = "Lasilix (diurétique de l'anse) kay-khrrj l-Potassium f l-boul -> risque d'hypokaliémie (troubles du rythme cardiaque)."
        ),
        QuizQuestion(
            id = "qcm_15",
            category = QuizCategory.MEDICAMENTS,
            question = "Quel est le traitement de première intention immédiat du choc anaphylactique ?",
            options = listOf(
                "Paracétamol IV",
                "Adrénaline IM dans la cuisse",
                "Furosémide IV",
                "Insuline rapide SC"
            ),
            correctIndex = 1,
            explanation = "Choc anaphylactique = Adrénaline 0,5 mg en IM f face antéro-latérale dyal la cuisse bla ta2khir!"
        ),
        // --- CALCULS ---
        QuizQuestion(
            id = "qcm_16",
            category = QuizCategory.CALCULS,
            question = "Vous devez perfuser 500 mL en 4 heures avec une tubulure standard (20 gtt/mL). Quel est le débit ?",
            options = listOf(
                "21 gouttes/min",
                "42 gouttes/min",
                "60 gouttes/min",
                "125 gouttes/min"
            ),
            correctIndex = 1,
            explanation = "(500 × 20) ÷ (4 × 60) = 10 000 ÷ 240 = 41,6 ≈ 42 gtt/min. (En mL/h : 500 ÷ 4 = 125 mL/h)."
        ),
        QuizQuestion(
            id = "qcm_17",
            category = QuizCategory.CALCULS,
            question = "Prescription : 250 mg IV. Flacon disponible : 500 mg / 4 mL. Quel volume prélever ?",
            options = listOf(
                "1 mL",
                "2 mL",
                "3 mL",
                "4 mL"
            ),
            correctIndex = 1,
            explanation = "Règle de trois : (250 × 4) ÷ 500 = 1 000 ÷ 500 = 2 mL."
        ),
        QuizQuestion(
            id = "qcm_18",
            category = QuizCategory.CALCULS,
            question = "Combien de milligrammes (mg) correspondent à 500 microgrammes (mcg) ?",
            options = listOf(
                "0,05 mg",
                "0,5 mg",
                "5 mg",
                "50 mg"
            ),
            correctIndex = 1,
            explanation = "1 mg = 1 000 mcg. Donc 500 mcg ÷ 1 000 = 0,5 mg."
        )
    )

    val flashcards: List<RevisionFlashcard> = listOf(
        // --- TUBES ---
        RevisionFlashcard(
            id = "fc_tube_bleu",
            category = FlashcardCategory.TUBES,
            frontTitle = "Tube Bleu (Citrate)",
            frontHint = "Pour quels bilans ? Quel ordre ?",
            backAnswer = "Hémostase : TP, INR, TCA, Fibrinogène",
            backDetail = "2e position (juste après hémocultures). Remplir OBLIGATOIREMENT jusqu'au trait."
        ),
        RevisionFlashcard(
            id = "fc_tube_violet",
            category = FlashcardCategory.TUBES,
            frontTitle = "Tube Violet (EDTA)",
            frontHint = "Pour quels bilans ?",
            backAnswer = "NFS, Groupe sanguin, HbA1c, Plaquettes",
            backDetail = "5e position (après Vert). Ne jamais le passer avant l'ionogramme (fausse K⁺)."
        ),
        RevisionFlashcard(
            id = "fc_tube_vert",
            category = FlashcardCategory.TUBES,
            frontTitle = "Tube Vert (Héparine)",
            frontHint = "Pour quels bilans ?",
            backAnswer = "Ionogramme, Urée, Créatinine, CRP, Bilan hépatique",
            backDetail = "4e position (après Bleu et Rouge/Jaune). Retourner 6–8 fois doucement."
        ),
        RevisionFlashcard(
            id = "fc_tube_gris",
            category = FlashcardCategory.TUBES,
            frontTitle = "Tube Gris (Fluorure)",
            frontHint = "Pour quels bilans ?",
            backAnswer = "Glycémie veineuse & Lactates",
            backDetail = "Dernier tube (6e position). Le fluorure bloque la dégradation du glucose."
        ),
        // --- NORMES BIO ---
        RevisionFlashcard(
            id = "fc_bio_k",
            category = FlashcardCategory.NORMES_BIO,
            frontTitle = "Kaliémie (K⁺) normale",
            frontHint = "Valeur sanguine chez l'adulte",
            backAnswer = "3,5 – 5,0 mmol/L",
            backDetail = "Danger vital (ECG + troubles du rythme) si K⁺ < 3,0 ou > 6,0 mmol/L."
        ),
        RevisionFlashcard(
            id = "fc_bio_na",
            category = FlashcardCategory.NORMES_BIO,
            frontTitle = "Natrémie (Na⁺) normale",
            frontHint = "Valeur sanguine chez l'adulte",
            backAnswer = "135 – 145 mmol/L",
            backDetail = "Hyponatrémie < 135 mmol/L • Hypernatrémie > 145 mmol/L."
        ),
        RevisionFlashcard(
            id = "fc_bio_hb",
            category = FlashcardCategory.NORMES_BIO,
            frontTitle = "Hémoglobine (Hb) normale",
            frontHint = "Adulte Homme / Femme",
            backAnswer = "H : 13 – 17 g/dL  •  F : 12 – 16 g/dL",
            backDetail = "Anémie définie par Hb < 13 g/dL (H) ou < 12 g/dL (F)."
        ),
        RevisionFlashcard(
            id = "fc_bio_gly",
            category = FlashcardCategory.NORMES_BIO,
            frontTitle = "Glycémie à jeun normale",
            frontHint = "En g/L et seuil diabète",
            backAnswer = "0,70 – 1,10 g/L",
            backDetail = "Hypoglycémie < 0,70 g/L • Diabète si ≥ 1,26 g/L à deux reprises."
        ),
        RevisionFlashcard(
            id = "fc_bio_plq",
            category = FlashcardCategory.NORMES_BIO,
            frontTitle = "Plaquettes normales",
            frontHint = "Numération sanguine",
            backAnswer = "150 000 – 400 000 / mm³",
            backDetail = "Thrombopénie < 150 000/mm³ (surveillance accrue sous héparine)."
        ),
        // --- ANTIDOTES ---
        RevisionFlashcard(
            id = "fc_ant_para",
            category = FlashcardCategory.ANTIDOTES,
            frontTitle = "Antidote : Paracétamol",
            frontHint = "Intoxication aiguë",
            backAnswer = "N-acétylcystéine (Fluimucil)",
            backDetail = "Protège le foie contre la nécrose hépatique."
        ),
        RevisionFlashcard(
            id = "fc_ant_morphine",
            category = FlashcardCategory.ANTIDOTES,
            frontTitle = "Antidote : Morphine / Opioïdes",
            frontHint = "Bradypnée + myosis serré",
            backAnswer = "Naloxone (Narcan)",
            backDetail = "Surveiller récidive de dépression respiratoire (demi-vie courte)."
        ),
        RevisionFlashcard(
            id = "fc_ant_avk",
            category = FlashcardCategory.ANTIDOTES,
            frontTitle = "Antidote : AVK (Sintrom)",
            frontHint = "Surdosage INR élevé",
            backAnswer = "Vitamine K₁ (± PPSB si urgence)",
            backDetail = "Arrêter AVK et contrôler l'INR selon prescription."
        ),
        RevisionFlashcard(
            id = "fc_ant_benzo",
            category = FlashcardCategory.ANTIDOTES,
            frontTitle = "Antidote : Benzodiazépines",
            frontHint = "Ex : Valium, Lexomil, Midazolam",
            backAnswer = "Flumazénil (Anexate)",
            backDetail = "Attention au risque convulsif si intoxication mixte."
        ),
        RevisionFlashcard(
            id = "fc_ant_hep",
            category = FlashcardCategory.ANTIDOTES,
            frontTitle = "Antidote : Héparine",
            frontHint = "Hémorragie sévère",
            backAnswer = "Sulfate de protamine",
            backDetail = "Neutralise totalement l'HNF et partiellement les HBPM."
        ),
        // --- ABREVIATIONS ---
        RevisionFlashcard(
            id = "fc_abr_vvp",
            category = FlashcardCategory.ABREVIATIONS,
            frontTitle = "VVP",
            frontHint = "Abréviation soins",
            backAnswer = "Voie Veineuse Périphérique",
            backDetail = "Cathéter court posé sur une veine périphérique (membre supérieur)."
        ),
        RevisionFlashcard(
            id = "fc_abr_dar",
            category = FlashcardCategory.ABREVIATIONS,
            frontTitle = "DAR",
            frontHint = "Transmissions ciblées",
            backAnswer = "Données – Actions – Résultats",
            backDetail = "Méthode structurée pour rédiger les transmissions infirmières."
        ),
        RevisionFlashcard(
            id = "fc_abr_oap",
            category = FlashcardCategory.ABREVIATIONS,
            frontTitle = "OAP",
            frontHint = "Urgence cardiorespiratoire",
            backAnswer = "Œdème Aigu du Poumon",
            backDetail = "Position assise jambes pendantes, O₂, Lasilix IV (sur PM)."
        ),
        RevisionFlashcard(
            id = "fc_abr_aes",
            category = FlashcardCategory.ABREVIATIONS,
            frontTitle = "AES",
            frontHint = "Sécurité au stage",
            backAnswer = "Accident d'Exposition au Sang",
            backDetail = "Laver 5 min savon + tremper 5 min antiseptique + urgences < 4 h."
        )
    )
}
