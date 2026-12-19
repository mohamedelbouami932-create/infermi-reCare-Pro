package com.example.data.model

object NursingCoursesCatalog {
    private val protocolAsCourses: List<NursingCourse>
        get() = ClinicalProtocolsCatalog.allProtocols.map { protocol ->
            val mappedCategory = when (protocol.category) {
                ProtocolCategory.NORMES_BIOLOGIQUES -> CourseCategory.NORMES_BIOLOGIQUES
                ProtocolCategory.GESTES_SOINS -> CourseCategory.GESTES_SOINS
                ProtocolCategory.URGENCES -> CourseCategory.URGENCES
            }
            val sections = buildList {
                if (protocol.keyValues.isNotEmpty()) {
                    add(
                        CourseSection(
                            heading = "Repères & Valeurs Clés",
                            bullets = listOf(protocol.summary),
                            keyValues = protocol.keyValues
                        )
                    )
                }
                if (protocol.steps.isNotEmpty()) {
                    add(
                        CourseSection(
                            heading = "Conduite à tenir / Étapes pratiques",
                            bullets = protocol.steps
                        )
                    )
                }
                if (protocol.alerts.isNotEmpty()) {
                    add(
                        CourseSection(
                            heading = "Points de vigilance & Alertes",
                            bullets = protocol.alerts
                        )
                    )
                }
            }
            NursingCourse(
                id = protocol.id,
                title = protocol.title,
                subtitle = protocol.subtitle,
                category = mappedCategory,
                readingTimeMinutes = when (protocol.category) {
                    ProtocolCategory.URGENCES -> 3
                    ProtocolCategory.GESTES_SOINS -> 5
                    ProtocolCategory.NORMES_BIOLOGIQUES -> 4
                },
                objectives = listOf(protocol.summary),
                sections = sections,
                essentialTakeaway = protocol.alerts.firstOrNull()
                    ?: "Toujours valider l'acte et la prescription auprès du référent ou médecin du service."
            )
        }

    val coreCourses: List<NursingCourse> = listOf(
        // ============================================================
        // 1. SOINS DE BASE
        // ============================================================
        NursingCourse(
            id = "cours_hygiene_mains",
            title = "Hygiène des mains & Précautions standard",
            subtitle = "Prévention des infections associées aux soins (IAS)",
            category = CourseCategory.SOINS_DE_BASE,
            readingTimeMinutes = 4,
            objectives = listOf(
                "Distinguer lavage simple, hygiénique et friction hydro-alcoolique (SHA).",
                "Appliquer les 5 indications de l'OMS pour l'hygiène des mains.",
                "Respecter les prérequis (ongles courts, sans bijoux ni vernis)."
            ),
            sections = listOf(
                CourseSection(
                    heading = "Les 5 indications de l'OMS",
                    bullets = listOf(
                        "1. Avant de toucher un patient.",
                        "2. Avant un geste aseptique (perfusion, pansement, sondage).",
                        "3. Après un risque d'exposition à un liquide biologique.",
                        "4. Après avoir touché un patient.",
                        "5. Après avoir touché l'environnement du patient."
                    )
                ),
                CourseSection(
                    heading = "Techniques & Durées",
                    bullets = listOf(
                        "Lavage simple (savon doux) : mains visiblement sales, souillées, ou après toilettes.",
                        "Friction SHA : technique de référence sur mains sèches et non souillées.",
                        "Enlever bagues, montre et bracelet ; manches courtes obligatoires."
                    ),
                    keyValues = listOf(
                        ClinicalKeyValue("Lavage simple", "40 – 60 secondes (rinçage + séchage papier)"),
                        ClinicalKeyValue("Friction SHA", "20 – 30 secondes (jusqu'au séchage complet)"),
                        ClinicalKeyValue("Lavage chirurgical", "3 – 5 minutes (avant acte au bloc)")
                    )
                )
            ),
            essentialTakeaway = "La friction hydro-alcoolique remplace le lavage simple sur mains propres et sèches. Les gants ne remplacent JAMAIS l'hygiène des mains."
        ),
        NursingCourse(
            id = "cours_refection_lit",
            title = "Réfection du lit & Installations du patient",
            subtitle = "Confort, sécurité, hygiène et prévention des complications",
            category = CourseCategory.SOINS_DE_BASE,
            readingTimeMinutes = 4,
            objectives = listOf(
                "Maîtriser la réfection du lit non occupé et du lit occupé.",
                "Choisir la position thérapeutique adaptée à chaque pathologie.",
                "Prévenir la transmission croisée lors de la manipulation du linge."
            ),
            sections = listOf(
                CourseSection(
                    heading = "Principes d'hygiène du linge",
                    bullets = listOf(
                        "Ne jamais secouer le linge (mise en suspension des germes).",
                        "Ne jamais poser le linge sale par terre ni le serrer contre sa tenue.",
                        "Rouler le linge sale vers l'intérieur et le déposer dans le sac adapté.",
                        "Lisser soigneusement les draps et alèses pour éviter les plis (risque d'escarres)."
                    )
                ),
                CourseSection(
                    heading = "Positions thérapeutiques essentielles",
                    bullets = listOf(
                        "Demi-assise (Fowler 30°–45°) : dyspnée, insuffisance cardiaque, alimentation, O₂.",
                        "Décubitus dorsal (DD) : repos standard, post-ponction lombaire (selon PM).",
                        "Décubitus latéral de sécurité (PLS) : trouble de conscience avec respiration conservée.",
                        "Trendelenburg (pieds surélevés) : choc hypovolémique / malaise vagal (selon PM)."
                    ),
                    keyValues = listOf(
                        ClinicalKeyValue("Position OAP", "Assis, jambes pendantes"),
                        ClinicalKeyValue("Sondage / Gynéco", "Décubitus dorsal, jambes fléchies"),
                        ClinicalKeyValue("Changement de côté", "Toutes les 2 – 3 h chez patient alité")
                    )
                )
            ),
            essentialTakeaway = "Travaillez toujours à hauteur ergonomique (lit au niveau des hanches), et remettez les barrières + sonnette à portée."
        ),
        NursingCourse(
            id = "cours_toilette_escarres",
            title = "Toilette au lit & Prévention des escarres",
            subtitle = "Soin relationnel, hygiène corporelle et protection cutanée",
            category = CourseCategory.SOINS_DE_BASE,
            readingTimeMinutes = 5,
            objectives = listOf(
                "Respecter la chronologie du soin du plus propre vers le plus sale.",
                "Identifier les principales zones d'appui à risque d'escarre.",
                "Reconnaître les 4 stades d'évolution d'une escarre."
            ),
            sections = listOf(
                CourseSection(
                    heading = "Chronologie de la toilette au lit",
                    bullets = listOf(
                        "Préparer le matériel, fermer fenêtres/porte, respecter la pudeur et l'autonomie.",
                        "Ordre : Visage & cou → Bras & mains → Thorax & abdomen → Jambes & pieds → Changer l'eau & gants → Dos & siège → Toilette intime (d'avant en arrière).",
                        "Sécher par tamponnement, surtout dans les plis cutanés."
                    )
                ),
                CourseSection(
                    heading = "Zones d'appui & Stades de l'escarre",
                    bullets = listOf(
                        "Décubitus dorsal : sacrum, talons, omoplates, occiput, coudes.",
                        "Décubitus latéral : trochanter, malléoles, condyles du genou, oreille.",
                        "Effleurage doux avec crème hydratante (jamais de massage vigoureux sur une rougeur !)."
                    ),
                    keyValues = listOf(
                        ClinicalKeyValue("Stade 1", "Érythème ne blanchissant pas à la pression"),
                        ClinicalKeyValue("Stade 2", "Phlyctène (cloque) ou abrasion cutanée"),
                        ClinicalKeyValue("Stade 3", "Nécrose / ulcère jusqu'au tissu sous-cutané"),
                        ClinicalKeyValue("Stade 4", "Atteinte profonde (muscle, tendon, os)")
                    )
                )
            ),
            essentialTakeaway = "Une rougeur persistante sur un point d'appui est une escarre stade 1 : décharger immédiatement la zone et ne jamais la masser."
        ),
        NursingCourse(
            id = "cours_injections_5b",
            title = "Injections parentérales & Règle des 5 B",
            subtitle = "Administration sécurisée : ID, SC, IM et IVD",
            category = CourseCategory.SOINS_DE_BASE,
            readingTimeMinutes = 5,
            objectives = listOf(
                "Appliquer rigoureusement la règle des 5 B avant toute administration.",
                "Connaître l'angle d'injection et les sites adaptés à chaque voie.",
                "Assurer l'élimination immédiate des aiguilles dans le conteneur OPCT."
            ),
            sections = listOf(
                CourseSection(
                    heading = "La règle des 5 B (+ traçabilité)",
                    bullets = listOf(
                        "Bon Patient, Bon Médicament, Bonne Dose, Bonne Voie, Bon Moment.",
                        "Toujours vérifier les allergies avant l'injection et tracer immédiatement après."
                    )
                ),
                CourseSection(
                    heading = "Angles d'insertion par voie",
                    bullets = listOf(
                        "Ne JAMAIS recapuchonner une aiguille usagée (risque d'AES).",
                        "Alterner les sites d'injection (insuline, HBPM) pour éviter les lipodystrophies."
                    ),
                    keyValues = listOf(
                        ClinicalKeyValue("Intradermique (ID)", "10° – 15° (avant-bras • test/BCG)"),
                        ClinicalKeyValue("Sous-cutanée (SC)", "45° ou 90° • pli cutané"),
                        ClinicalKeyValue("Intramusculaire (IM)", "90° (quart sup.-ext. fesse, cuisse, deltoïde)"),
                        ClinicalKeyValue("Intraveineuse (IVD)", "15° – 30° dans la veine (reflux)")
                    )
                )
            ),
            essentialTakeaway = "En cas d'AES : ne pas faire saigner, laver 5 min au savon, tremper 5 min dans un antiseptique et consulter en urgence (< 4 h)."
        ),
        NursingCourse(
            id = "cours_prelevements_tubes",
            title = "Prélèvements veineux & Ordre des tubes",
            subtitle = "Codes couleur des tubes et règles pré-analytiques",
            category = CourseCategory.SOINS_DE_BASE,
            readingTimeMinutes = 4,
            objectives = listOf(
                "Respecter l'ordre officiel des tubes pour éviter les contaminations.",
                "Identifier le tube adapté à chaque bilan biologique.",
                "Prévenir l'hémolyse et la coagulation des prélèvements."
            ),
            sections = listOf(
                CourseSection(
                    heading = "Ordre de prélèvement recommandé",
                    bullets = listOf(
                        "Homogénéiser chaque tube par 6 à 8 retournements doux (jamais secouer !).",
                        "Vérifier l'identité du patient AVANT d'étiqueter les tubes au lit du malade.",
                        "Ne pas laisser le garrot plus d'une minute."
                    ),
                    keyValues = listOf(
                        ClinicalKeyValue("1. Hémocultures", "Flacons aérobie puis anaérobie (asepsie stricte)"),
                        ClinicalKeyValue("2. Tube Bleu (Citrate)", "TP, INR, TCA, Fibrinogène (remplir au trait)"),
                        ClinicalKeyValue("3. Tube Rouge / Jaune", "Sérologies, hormono, parfois biochimie"),
                        ClinicalKeyValue("4. Tube Vert (Héparine)", "Ionogramme, Urée, Créat, CRP, bilan hépatique"),
                        ClinicalKeyValue("5. Tube Violet (EDTA)", "NFS, groupe sanguin, HbA1c"),
                        ClinicalKeyValue("6. Tube Gris (Fluorure)", "Glycémie veineuse, lactates")
                    )
                )
            ),
            essentialTakeaway = "Ne jamais prélever le tube Violet (EDTA) avant le Vert ou le Rouge : le potassium contenu dans l'EDTA fausserait gravement la kaliémie !"
        ),

        // ============================================================
        // 2. PARAMÈTRES VITAUX
        // ============================================================
        NursingCourse(
            id = "cours_temperature",
            title = "Température corporelle",
            subtitle = "Thermorégulation, sites de mesure et courbes thermiques",
            category = CourseCategory.PARAMETRES_VITAUX,
            readingTimeMinutes = 4,
            objectives = listOf(
                "Connaître les valeurs normales et les seuils de fièvre / hypothermie.",
                "Choisir le site de mesure adapté et appliquer les corrections."
            ),
            sections = listOf(
                CourseSection(
                    heading = "Seuils cliniques (Adulte)",
                    bullets = listOf(
                        "Fébricule : légère élévation thermique à surveiller (37,6 – 38,0 °C).",
                        "Fièvre : penser aux hémocultures si ≥ 38,5 °C avec frissons (sur PM).",
                        "Hypothermie : urgence potentielle en dessous de 35,0 °C."
                    ),
                    keyValues = listOf(
                        ClinicalKeyValue("Normale (centrale)", "36,5 – 37,5 °C"),
                        ClinicalKeyValue("Fièvre modérée / élevée", "38,1 – 38,5 °C  /  > 38,5 °C"),
                        ClinicalKeyValue("Hypothermie", "< 35,5 °C (sévère < 32 °C)")
                    )
                ),
                CourseSection(
                    heading = "Sites de mesure",
                    bullets = listOf(
                        "Rectale : référence centrale (contre-indiquée si neutropénie ou diarrhée).",
                        "Axillaire / Buccale : ajouter environ +0,5 °C.",
                        "Tympanique : rapide mais faussée par un bouchon de cérumen."
                    )
                )
            ),
            essentialTakeaway = "La fièvre accélère le pouls (+10 à +15 bpm par degré au-dessus de 37 °C) : toujours surveiller FC, TA et hydratation."
        ),
        NursingCourse(
            id = "cours_tension_arterielle",
            title = "Tension Artérielle (TA)",
            subtitle = "Pression systolique / diastolique, technique et seuils",
            category = CourseCategory.PARAMETRES_VITAUX,
            readingTimeMinutes = 4,
            objectives = listOf(
                "Mesurer correctement la TA (repos, brassard adapté).",
                "Interpréter la PAS et la PAD et détecter l'hypotension."
            ),
            sections = listOf(
                CourseSection(
                    heading = "Conditions de mesure",
                    bullets = listOf(
                        "Repos de 5 à 10 min, bras nu soutenu au niveau du cœur.",
                        "Éviter le bras perfusé, fistule AV ou côté curage ganglionnaire."
                    ),
                    keyValues = listOf(
                        ClinicalKeyValue("Hypotension", "PAS < 90 mmHg"),
                        ClinicalKeyValue("TA normale / optimale", "< 130 / 85 mmHg"),
                        ClinicalKeyValue("HTA (seuil)", "≥ 140 / 90 mmHg"),
                        ClinicalKeyValue("Crise hypertensive", "≥ 180 / 110 mmHg + signes")
                    )
                )
            ),
            essentialTakeaway = "Devant une TA très basse (< 90) ou très haute (≥ 180/110), contrôler sur l'autre bras avec brassard adapté et alerter le médecin."
        ),
        NursingCourse(
            id = "cours_pouls_fc",
            title = "Pouls & Fréquence Cardiaque (FC)",
            subtitle = "Palpation artérielle, rythme, amplitude et anomalies",
            category = CourseCategory.PARAMETRES_VITAUX,
            readingTimeMinutes = 4,
            objectives = listOf(
                "Localiser les sites de prise du pouls.",
                "Évaluer fréquence, régularité et amplitude."
            ),
            sections = listOf(
                CourseSection(
                    heading = "Sites & Valeurs usuelles",
                    bullets = listOf(
                        "Radial : index + majeur (jamais le pouce !).",
                        "Carotidien / Fémoral : référence en urgence / choc.",
                        "Compter 60 s complètes si le pouls est irrégulier."
                    ),
                    keyValues = listOf(
                        ClinicalKeyValue("Adulte normal", "60 – 100 bpm"),
                        ClinicalKeyValue("Bradycardie / Tachycardie", "< 60 bpm  /  > 100 bpm"),
                        ClinicalKeyValue("Enfant (1 – 10 ans)", "80 – 120 bpm"),
                        ClinicalKeyValue("Nourrisson", "110 – 160 bpm")
                    )
                )
            ),
            essentialTakeaway = "Un pouls faible et rapide (filant) évoque un état de choc : mesurer immédiatement la TA et les signes de perfusion périphérique."
        ),
        NursingCourse(
            id = "cours_respiration_spo2",
            title = "Fréquence Respiratoire (FR) & SpO₂",
            subtitle = "Surveillance de la ventilation et de l'oxygénation",
            category = CourseCategory.PARAMETRES_VITAUX,
            readingTimeMinutes = 4,
            objectives = listOf(
                "Mesurer la FR sur 1 minute à l'insu du patient.",
                "Interpréter la SpO₂ selon le terrain (normal vs BPCO)."
            ),
            sections = listOf(
                CourseSection(
                    heading = "Valeurs normales & Anomalies",
                    bullets = listOf(
                        "Polypnée (> 20/min) : infection, OAP, douleur, anxiété.",
                        "Bradypnée (< 12/min) : opioïdes, épuisement respiratoire grave.",
                        "Enlever vernis foncé et vérifier la chaleur des doigts pour la SpO₂."
                    ),
                    keyValues = listOf(
                        ClinicalKeyValue("FR Adulte normale", "12 – 20 cycles / min"),
                        ClinicalKeyValue("FR Nourrisson", "30 – 45 cycles / min"),
                        ClinicalKeyValue("SpO₂ normale (AA)", "95 – 100 %"),
                        ClinicalKeyValue("Cible BPCO", "88 – 92 % (sur PM)")
                    )
                )
            ),
            essentialTakeaway = "La FR et les signes de lutte alertent plus tôt que la chute de SpO₂ sous oxygène."
        ),
        NursingCourse(
            id = "cours_diurese_bilan",
            title = "Diurèse & Bilan hydrique",
            subtitle = "Surveillance rénale, aspect des urines et entrées/sorties",
            category = CourseCategory.PARAMETRES_VITAUX,
            readingTimeMinutes = 4,
            objectives = listOf(
                "Quantifier la diurèse des 24 h et la diurèse horaire.",
                "Calculer le bilan hydrique (Entrées – Sorties)."
            ),
            sections = listOf(
                CourseSection(
                    heading = "Repères quantitatifs",
                    bullets = listOf(
                        "Observer aspect, couleur, odeur et réaliser une BU devant tout signe d'appel.",
                        "Bilan positif = rétention hydrique ; bilan négatif = déshydratation."
                    ),
                    keyValues = listOf(
                        ClinicalKeyValue("Diurèse normale (24h)", "800 – 1 500 mL / 24h"),
                        ClinicalKeyValue("Diurèse horaire min.", "≥ 0,5 mL / kg / h (≈ 30 mL/h)"),
                        ClinicalKeyValue("Oligurie / Anurie", "< 500 mL/24h  /  < 100 mL/24h"),
                        ClinicalKeyValue("Polyurie", "> 2 500 – 3 000 mL / 24h")
                    )
                )
            ),
            essentialTakeaway = "Une oligurie précoce traduit souvent une hypoperfusion rénale ou un globe vésical."
        ),

        // ============================================================
        // 3. SIGNES CLINIQUES
        // ============================================================
        NursingCourse(
            id = "cours_signes_douleur",
            title = "Signes de la douleur & Évaluation",
            subtitle = "Échelles EVA / EN / EVS et interrogatoire PQRST",
            category = CourseCategory.SIGNES_CLINIQUES,
            readingTimeMinutes = 4,
            objectives = listOf(
                "Évaluer la douleur avec la méthode PQRST.",
                "Choisir l'échelle adaptée (communicant vs non communicant)."
            ),
            sections = listOf(
                CourseSection(
                    heading = "Méthode PQRST & Échelles",
                    bullets = listOf(
                        "P : Provoquée/Palliée • Q : Qualité • R : Région/Irradiation • S : Sévérité • T : Temps.",
                        "Signes végétatifs : tachycardie, HTA, sueurs, pâleur, polypnée.",
                        "Réévaluer 15–30 min après IV, 45–60 min après PO."
                    ),
                    keyValues = listOf(
                        ClinicalKeyValue("EVA / EN (0 – 10)", "1–3 légère | 4–6 modérée | 7–10 intense"),
                        ClinicalKeyValue("Patient non communicant", "Algoplus / Doloplus")
                    )
                )
            ),
            essentialTakeaway = "Toute douleur thoracique constrictive irradiant vers le bras gauche ou la mâchoire est une urgence vitale : repos, constantes, ECG et alerte."
        ),
        NursingCourse(
            id = "cours_signes_respi_cardio",
            title = "Signes de détresse respiratoire & choc",
            subtitle = "Repérage rapide des drapeaux rouges vitaux",
            category = CourseCategory.SIGNES_CLINIQUES,
            readingTimeMinutes = 5,
            objectives = listOf(
                "Détecter les signes de lutte respiratoire et d'hypoperfusion.",
                "Évaluer le temps de recoloration cutanée (TRC)."
            ),
            sections = listOf(
                CourseSection(
                    heading = "Drapeaux rouges vitaux",
                    bullets = listOf(
                        "Respiratoire : tirage intercostal/sus-sternal, battement des ailes du nez, balancement thoraco-abdominal, cyanose, impossibilité de parler.",
                        "Choc : marbrures aux genoux, extrémités froides, sueurs, confusion, tachycardie, hypotension tardive."
                    ),
                    keyValues = listOf(
                        ClinicalKeyValue("TRC normal", "< 3 secondes"),
                        ClinicalKeyValue("TRC allongé (alerte)", "≥ 3 secondes (choc / hypoperfusion)")
                    )
                )
            ),
            essentialTakeaway = "La chute de TA est un signe TARDIF du choc : surveillez d'abord marbrures, tachycardie, TRC ≥ 3 s et confusion."
        ),
        NursingCourse(
            id = "cours_signes_neuro_digestifs",
            title = "Signes neurologiques & digestifs",
            subtitle = "Vigilance, pupilles, déficit moteur et signes abdominaux",
            category = CourseCategory.SIGNES_CLINIQUES,
            readingTimeMinutes = 4,
            objectives = listOf(
                "Surveiller l'état de conscience (Glasgow) et les pupilles.",
                "Différencier les principaux signes hémorragiques digestifs."
            ),
            sections = listOf(
                CourseSection(
                    heading = "Signes neurologiques & digestifs clés",
                    bullets = listOf(
                        "Neuro : confusion, somnolence, coma, anisocorie (asymétrie pupillaire), raideur de nuque + fièvre.",
                        "Digestif : hématémèse (vomissement de sang), méléna (selles noires goudronneuses), rectorragie (sang rouge), défense / ventre de bois."
                    ),
                    keyValues = listOf(
                        ClinicalKeyValue("Anisocorie", "Asymétrie pupillaire = urgence neuro"),
                        ClinicalKeyValue("Myosis bilatéral serré", "Intoxication morphinique / opioïdes")
                    )
                )
            ),
            essentialTakeaway = "Devant tout trouble brutal de conscience ou déficit moteur, réaliser une glycémie capillaire immédiate."
        ),
        NursingCourse(
            id = "cours_signes_generaux_cutanes",
            title = "Signes généraux & cutanéo-muqueux",
            subtitle = "Observation clinique globale : teint, hydratation, œdèmes",
            category = CourseCategory.SIGNES_CLINIQUES,
            readingTimeMinutes = 4,
            objectives = listOf(
                "Interpréter pâleur, cyanose, ictère et urticaire.",
                "Dépister déshydratation et œdèmes (signe du godet)."
            ),
            sections = listOf(
                CourseSection(
                    heading = "Inspection cutanéo-muqueuse",
                    bullets = listOf(
                        "Pâleur : anémie / hémorragie • Cyanose : hypoxémie • Ictère : bilirubine élevée • Urticaire : allergie.",
                        "Pli cutané persistant + muqueuses sèches = déshydratation.",
                        "Œdèmes des membres inférieurs prenant le godet = surcharge hydrique."
                    ),
                    keyValues = listOf(
                        ClinicalKeyValue("AEG (Triade)", "Asthénie + Anorexie + Amaigrissement"),
                        ClinicalKeyValue("Signe du godet", "Dépression persistante à la pression")
                    )
                )
            ),
            essentialTakeaway = "L'observation clinique globale (teint, respiration, conscience, peau) commence dès l'entrée dans la chambre."
        )
    )

    val allCourses: List<NursingCourse> by lazy {
        coreCourses +
            PathologiesCoursesData.allPathologies +
            MedicationsCoursesData.allMedications +
            protocolAsCourses
    }
}
