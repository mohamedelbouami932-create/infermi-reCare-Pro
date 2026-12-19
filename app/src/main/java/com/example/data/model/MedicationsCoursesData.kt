package com.example.data.model

object MedicationsCoursesData {
    val allMedications: List<NursingCourse> = listOf(
        NursingCourse(
            id = "med_amox_augmentin",
            title = "Amoxicilline / Augmentin",
            subtitle = "Antibiotique • Bêtalactamine (Pénicilline A)",
            category = CourseCategory.MEDICAMENTS,
            readingTimeMinutes = 4,
            objectives = listOf(
                "Connaître les indications majeures et la voie d'administration.",
                "Dépister précocement une réaction allergique aux pénicillines.",
                "Respecter le rythme de prise et la durée du traitement."
            ),
            sections = listOf(
                CourseSection(
                    heading = "Indications & Posologie usuelle (Adulte)",
                    bullets = listOf(
                        "Infections ORL, respiratoires (pneumopathie), urinaires et cutanées.",
                        "Augmentin = Amoxicilline + Acide clavulanique (inhibiteur de bêtalactamase).",
                        "IV : diluer selon protocole et perfuser lentement (30 min) ou IVD très lente."
                    ),
                    keyValues = listOf(
                        ClinicalKeyValue("Voies", "PO / IV lente"),
                        ClinicalKeyValue("Rythme habituel", "1 g toutes les 8 h (selon PM)"),
                        ClinicalKeyValue("Antidote allergie", "Adrénaline IM si anaphylaxie")
                    )
                ),
                CourseSection(
                    heading = "Effets indésirables & Surveillance infirmière",
                    bullets = listOf(
                        "TOUJOURS rechercher un antécédent d'allergie aux pénicillines avant la 1re dose.",
                        "Troubles digestifs fréquents (nausées, diarrhée) : prise au début des repas pour Augmentin PO.",
                        "Éruption cutanée, urticaire, œdème de Quincke, dyspnée : arrêt immédiat et alerte médecin.",
                        "Surveiller la courbe thermique, la CRP et le transit (risque de colite à C. difficile)."
                    )
                )
            ),
            essentialTakeaway = "Avant toute 1re injection de bêtalactamine : vérifier l'allergie, préparer la surveillance 15–30 min et avoir de l'adrénaline accessible."
        ),
        NursingCourse(
            id = "med_ceftriaxone",
            title = "Ceftriaxone (Rocéphine)",
            subtitle = "Antibiotique • Céphalosporine de 3e génération (C3G)",
            category = CourseCategory.MEDICAMENTS,
            readingTimeMinutes = 3,
            objectives = listOf(
                "Appliquer les précautions de dilution et d'incompatibilité IV.",
                "Connaître les indications hospitalières fréquentes (méningite, PNA, pneumopathie)."
            ),
            sections = listOf(
                CourseSection(
                    heading = "Indications & Administration",
                    bullets = listOf(
                        "Infections sévères : pyélonéphrite aiguë, méningite, pneumopathie, sepsis.",
                        "Demie-vie longue permettant souvent 1 injection par jour (1 à 2 g/24 h selon PM).",
                        "Ne JAMAIS mélanger dans la même tubulure avec des solutions contenant du calcium (Ringer Lactate)."
                    ),
                    keyValues = listOf(
                        ClinicalKeyValue("Voies", "IV lente / Perfusion / IM profonde"),
                        ClinicalKeyValue("Incompatibilité", "Calcium / Ringer Lactate")
                    )
                ),
                CourseSection(
                    heading = "Effets indésirables & Surveillance",
                    bullets = listOf(
                        "Allergie croisée possible avec les pénicillines (surveiller peau et respiration).",
                        "Douleur au point d'injection IM (préparer avec lidocaïne si fourni et autorisé, jamais en IV !).",
                        "Diarrhée, perturbation hépatique ou biliaire lors de traitements prolongés."
                    )
                )
            ),
            essentialTakeaway = "La Ceftriaxone diluée à la lidocaïne est strictement réservée à la voie IM — JAMAIS en IV."
        ),
        NursingCourse(
            id = "med_paracetamol",
            title = "Paracétamol (Perfalgan / Doliprane)",
            subtitle = "Antalgique palier 1 & Antipyrétique",
            category = CourseCategory.MEDICAMENTS,
            readingTimeMinutes = 3,
            objectives = listOf(
                "Respecter la dose maximale journalière et l'intervalle entre prises.",
                "Identifier le risque d'hépatotoxicité et son antidote."
            ),
            sections = listOf(
                CourseSection(
                    heading = "Posologie & Repères de sécurité",
                    bullets = listOf(
                        "Traitement de 1re intention des douleurs légères à modérées et de la fièvre.",
                        "En IV (flacon 1 g / 100 mL) : perfuser en 15 minutes.",
                        "Adapter la dose si poids < 50 kg, dénutrition ou insuffisance hépatique."
                    ),
                    keyValues = listOf(
                        ClinicalKeyValue("Dose max adulte", "4 g / 24 h (3 g si risque hépatique)"),
                        ClinicalKeyValue("Intervalle min.", "4 h (6 h si IR sévère)"),
                        ClinicalKeyValue("Antidote surdosage", "N-acétylcystéine (Fluimucil)")
                    )
                ),
                CourseSection(
                    heading = "Surveillance infirmière",
                    bullets = listOf(
                        "Réévaluer la douleur (EVA/EN) ou la température 30 à 60 min après administration.",
                        "Vérifier qu'aucun autre médicament associé ne contient du paracétamol (risque de cumul)."
                    )
                )
            ),
            essentialTakeaway = "Ne jamais dépasser 4 g/24 h chez l'adulte (> 50 kg). En cas d'intoxication aiguë, l'antidote est la N-acétylcystéine."
        ),
        NursingCourse(
            id = "med_furosemide",
            title = "Furosémide (Lasilix)",
            subtitle = "Diurétique de l'anse • Surcharge & OAP",
            category = CourseCategory.MEDICAMENTS,
            readingTimeMinutes = 4,
            objectives = listOf(
                "Comprendre son action rapide dans l'OAP et l'insuffisance cardiaque.",
                "Surveiller la kaliémie, la diurèse, la tension artérielle et le poids."
            ),
            sections = listOf(
                CourseSection(
                    heading = "Indications & Effets attendus",
                    bullets = listOf(
                        "Œdème aigu du poumon (OAP), insuffisance cardiaque décompensée, œdèmes rénaux.",
                        "Action IV très rapide (5–15 min) entraînant une diurèse abondante.",
                        "Administrer le matin en prise PO pour éviter la nycturie."
                    ),
                    keyValues = listOf(
                        ClinicalKeyValue("Délai action IV", "5 – 15 min (pic 30 min)"),
                        ClinicalKeyValue("Risque électrolytique", "Hypokaliémie +++ (< 3,5 mmol/L)"),
                        ClinicalKeyValue("Surveillance poids", "Même heure, même balance")
                    )
                ),
                CourseSection(
                    heading = "Effets indésirables & Surveillance infirmière",
                    bullets = listOf(
                        "Hypotension artérielle, déshydratation, insuffisance rénale fonctionnelle.",
                        "Hypokaliémie (crampes, troubles du rythme cardiaque) : contrôler l'ionogramme et l'ECG.",
                        "Surveiller strictement la diurèse horaire et le bilan entrées/sorties.",
                        "Ototoxicité possible en cas d'injection IV trop rapide à fortes doses."
                    )
                )
            ),
            essentialTakeaway = "Sous Lasilix : penser au trio Diurèse – TA – Kaliémie (K⁺). Une hypokaliémie expose à des troubles du rythme graves."
        ),
        NursingCourse(
            id = "med_hbpm",
            title = "HBPM — Enoxaparine (Lovenox)",
            subtitle = "Anticoagulant injectable • Prévention & traitement TVP/EP",
            category = CourseCategory.MEDICAMENTS,
            readingTimeMinutes = 4,
            objectives = listOf(
                "Réaliser correctement l'injection sous-cutanée sans purger la bulle d'air.",
                "Dépister les signes hémorragiques et la thrombopénie induite par l'héparine (TIH)."
            ),
            sections = listOf(
                CourseSection(
                    heading = "Technique d'injection SC",
                    bullets = listOf(
                        "Site : ceinture abdominale antéro-latérale (en alternant gauche/droite).",
                        "Pincer un pli cutané, piquer à 90°, maintenir le pli pendant l'injection.",
                        "NE PAS purger la bulle d'air de la seringue pré-remplie (garantit la dose complète).",
                        "NE PAS masser le point d'injection après retrait (risque d'hématome)."
                    ),
                    keyValues = listOf(
                        ClinicalKeyValue("Biologie clé", "Plaquettes (risque TIH)"),
                        ClinicalKeyValue("Fonction rénale", "Clairance créatinine avant PM"),
                        ClinicalKeyValue("Antidote (partiel)", "Sulfate de protamine")
                    )
                ),
                CourseSection(
                    heading = "Surveillance infirmière",
                    bullets = listOf(
                        "Rechercher tout saignement (gingivorragies, épistaxis, hématurie, méléna, hématomes).",
                        "Surveiller la numération plaquettaire selon le protocole (dépistage TIH).",
                        "Ne jamais associer à un AINS sans avis médical (majoration du risque hémorragique)."
                    )
                )
            ),
            essentialTakeaway = "Pour une seringue pré-remplie de Lovenox : ne pas purger la bulle d'air et ne pas masser après l'injection."
        ),
        NursingCourse(
            id = "med_avk",
            title = "AVK — Acénocoumarol (Sintrom)",
            subtitle = "Anticoagulant oral • Surveillance INR",
            category = CourseCategory.MEDICAMENTS,
            readingTimeMinutes = 4,
            objectives = listOf(
                "Connaître la zone thérapeutique de l'INR et l'antidote (Vitamine K).",
                "Éduquer le patient aux règles de sécurité (régime, automédication, signes d'alerte)."
            ),
            sections = listOf(
                CourseSection(
                    heading = "Surveillance biologique & Antidote",
                    bullets = listOf(
                        "Prise à heure fixe (souvent le soir pour adapter la dose selon l'INR du matin).",
                        "Aliments riches en vitamine K (choux, brocolis, épinards) : pas interdits mais consommation régulière sans excès brutal."
                    ),
                    keyValues = listOf(
                        ClinicalKeyValue("INR cible standard", "2,0 – 3,0 (valve méca : 2,5 – 3,5)"),
                        ClinicalKeyValue("INR > 4 ou > 5", "Risque hémorragique élevé (alerte)"),
                        ClinicalKeyValue("Antidote spécifique", "Vitamine K₁ (± PPSB si urgence)")
                    )
                ),
                CourseSection(
                    heading = "Éducation thérapeutique",
                    bullets = listOf(
                        "Zéro automédication (éviter aspirine, AINS, certains antibiotiques et plantes).",
                        "Porter une carte de suivi AVK sur soi et prévenir dentiste/chirurgien.",
                        "Consulter en urgence si saignement inhabituel, sang dans les selles/urines ou céphalées brutales."
                    )
                )
            ),
            essentialTakeaway = "AVK = suivi par INR (tube bleu). L'antidote est la vitamine K₁, et toute hémorragie grave impose un avis urgent."
        ),
        NursingCourse(
            id = "med_insulines",
            title = "Insulines (Rapide & Lente)",
            subtitle = "Antidiabétique injectable • Contrôle glycémique",
            category = CourseCategory.MEDICAMENTS,
            readingTimeMinutes = 4,
            objectives = listOf(
                "Différencier insuline rapide (avant repas) et insuline basale/lente.",
                "Maîtriser la rotation des sites et la conduite devant une hypoglycémie."
            ),
            sections = listOf(
                CourseSection(
                    heading = "Types d'insulines & Conservation",
                    bullets = listOf(
                        "Rapide (Actrapid, Novorapid, Humalog) : délai 10–30 min, couvre le repas / bolus de correction.",
                        "Lente / Basale (Lantus, Levemir, Toujeo) : action 18–24 h, prise à heure fixe.",
                        "Avant ouverture : au réfrigérateur (2–8 °C). Après ouverture : à température ambiante (≤ 28 jours)."
                    ),
                    keyValues = listOf(
                        ClinicalKeyValue("Seuil hypoglycémie", "< 0,70 g/L (resucrage immédiat)"),
                        ClinicalKeyValue("Resucrage PO", "15 g de sucre rapide si conscient"),
                        ClinicalKeyValue("Si inconscient", "G30% IV ou Glucagon IM/SC")
                    )
                ),
                CourseSection(
                    heading = "Points de vigilance infirmiers",
                    bullets = listOf(
                        "Alterner systématiquement les sites (abdomen, cuisses, bras) pour éviter les lipodystrophies.",
                        "TOUJOURS vérifier la glycémie capillaire avant d'injecter une insuline rapide.",
                        "Surveiller les signes d'hypoglycémie : sueurs, tremblements, pâleur, faim, confusion."
                    )
                )
            ),
            essentialTakeaway = "Ne jamais injecter une insuline rapide si le patient ne peut pas manger sans avis médical. Contrôler le dextro avant et recontrôler 15 min après un resucrage."
        ),
        NursingCourse(
            id = "med_corticoides",
            title = "Corticoïdes (Solumédrol / Prédnisone)",
            subtitle = "Anti-inflammatoires stéroïdiens • Asthme, allergie, maladies auto-immunes",
            category = CourseCategory.MEDICAMENTS,
            readingTimeMinutes = 4,
            objectives = listOf(
                "Connaître les principaux effets secondaires à court et long terme.",
                "Appliquer les règles d'administration et ne jamais arrêter brutalement."
            ),
            sections = listOf(
                CourseSection(
                    heading = "Règles d'administration",
                    bullets = listOf(
                        "Prise de préférence le MATIN (respect du rythme physiologique du cortisol et évite l'insomnie).",
                        "Au cours d'un repas pour limiter l'irritation gastrique (protecteur gastrique souvent associé).",
                        "Ne JAMAIS arrêter brutalement un traitement prolongé (risque d'insuffisance surrénalienne aiguë)."
                    ),
                    keyValues = listOf(
                        ClinicalKeyValue("Effets clés", "Hyperglycémie, HTA, rétention H₂O/Na"),
                        ClinicalKeyValue("Régime si prolongé", "Pauvre en sel/sucres rapides, riche en Ca/K")
                    )
                ),
                CourseSection(
                    heading = "Surveillance infirmière",
                    bullets = listOf(
                        "Glycémie capillaire (surtout chez le diabétique), TA, poids et œdèmes.",
                        "Douleurs épigastriques (risque d'ulcère gastroduodénal).",
                        "Risque infectieux majoré (masquage de la fièvre) et agitation/troubles du sommeil."
                    )
                )
            ),
            essentialTakeaway = "Corticoïdes = prise le matin + surveillance glycémie / TA / estomac + décroissance progressive (jamais d'arrêt brutal)."
        ),
        NursingCourse(
            id = "med_ains",
            title = "AINS (Ibuprofène / Kétoprofène)",
            subtitle = "Anti-inflammatoires non stéroïdiens • Antalgique & Anti-inflammatoire",
            category = CourseCategory.MEDICAMENTS,
            readingTimeMinutes = 3,
            objectives = listOf(
                "Reconnaître les contre-indications absolues et relatives des AINS.",
                "Sensibiliser au risque rénal, digestif et infectieux."
            ),
            sections = listOf(
                CourseSection(
                    heading = "Contre-indications majeures",
                    bullets = listOf(
                        "Ulcère gastrique évolutif, insuffisance rénale ou insuffisance cardiaque sévère.",
                        "Grossesse (surtout à partir du 6e mois — strictement contre-indiqué).",
                        "Antécédent d'asthme déclenché par l'aspirine ou les AINS.",
                        "À éviter en cas d'infection cutanée sévère / varicelle (risque de cellulite grave)."
                    ),
                    keyValues = listOf(
                        ClinicalKeyValue("Administration PO", "Pendant le repas + grand verre d'eau"),
                        ClinicalKeyValue("Risque majeur", "Digestif, Rénal, Hémorragique")
                    )
                ),
                CourseSection(
                    heading = "Surveillance infirmière",
                    bullets = listOf(
                        "Surveiller épigastralgies, selles noires (méléna), diurèse et créatinine.",
                        "Attention aux associations dangereuses : anticoagulants, corticoïdes, lithium, autres AINS."
                    )
                )
            ),
            essentialTakeaway = "Les AINS ne sont jamais anodins : vérifier grossesse, estomac, rein, anticoagulants et infection avant toute administration."
        ),
        NursingCourse(
            id = "med_adrenaline_salbutamol",
            title = "Adrénaline & Salbutamol (Urgences)",
            subtitle = "Catécholamine d'urgence & Bronchodilatateur β₂-mimétique",
            category = CourseCategory.MEDICAMENTS,
            readingTimeMinutes = 4,
            objectives = listOf(
                "Mémoriser la voie et la dose d'adrénaline dans le choc anaphylactique.",
                "Connaître la surveillance sous nébulisation de Salbutamol (Ventoline)."
            ),
            sections = listOf(
                CourseSection(
                    heading = "Adrénaline (Épinéphrine)",
                    bullets = listOf(
                        "Choc anaphylactique : 1re intention immédiate en IM (face antéro-latérale de la cuisse).",
                        "Arrêt cardio-respiratoire (ACR) : IV directe 1 mg toutes les 3–5 min selon protocole ALS.",
                        "Surveiller FC, TA, scope ECG, SpO₂ et coloration cutanée en continu."
                    ),
                    keyValues = listOf(
                        ClinicalKeyValue("Anaphylaxie (Adulte)", "0,5 mg IM (0,01 mg/kg enfant)"),
                        ClinicalKeyValue("ACR (Adulte)", "1 mg IV toutes les 3–5 min")
                    )
                ),
                CourseSection(
                    heading = "Salbutamol (Ventoline)",
                    bullets = listOf(
                        "Crise d'asthme et bronchospasme : nébulisation (souvent sous O₂) ou aérosol doseur + chambre.",
                        "Effets indésirables fréquents : tachycardie, tremblements des mains, hypokaliémie.",
                        "Surveiller FR, sibilants, SpO₂ et FC avant/après chaque nébulisation."
                    )
                )
            ),
            essentialTakeaway = "Dans le choc anaphylactique, l'adrénaline IM dans la cuisse est le geste qui sauve : ne jamais retarder son injection."
        )
    )
}
