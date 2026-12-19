package com.example.data.model

object PathologiesCoursesData {
    val allPathologies: List<NursingCourse> = listOf(
        NursingCourse(
            id = "cours_patho_hta",
            title = "Hypertension Artérielle (HTA)",
            subtitle = "Élévation chronique de la pression artérielle ≥ 140/90 mmHg",
            category = CourseCategory.PATHOLOGIES,
            readingTimeMinutes = 5,
            objectives = listOf(
                "Définir l'HTA et identifier les facteurs de risque modifiables.",
                "Reconnaître les signes d'alerte d'une poussée hypertensive.",
                "Assurer la surveillance et l'éducation thérapeutique du patient."
            ),
            sections = listOf(
                CourseSection(
                    heading = "Définition & Facteurs de risque",
                    bullets = listOf(
                        "HTA confirmée si PAS ≥ 140 mmHg et/ou PAD ≥ 90 mmHg à plusieurs reprises au repos.",
                        "90–95 % des cas sont essentiels (sans cause unique) ; 5–10 % sont secondaires (rénale, endocrinienne).",
                        "Facteurs de risque : âge, hérédité, sel excessif, obésité, sédentarité, tabac, stress, diabète."
                    ),
                    keyValues = listOf(
                        ClinicalKeyValue("Grade 1 (légère)", "140–159 / 90–99 mmHg"),
                        ClinicalKeyValue("Grade 2 (modérée)", "160–179 / 100–109 mmHg"),
                        ClinicalKeyValue("Grade 3 (sévère)", "≥ 180 / 110 mmHg")
                    )
                ),
                CourseSection(
                    heading = "Signes cliniques & Complications",
                    bullets = listOf(
                        "Souvent silencieuse (« tueur silencieux ») : découverte fortuite.",
                        "Signes évocateurs : céphalées matinales occipitales, acouphènes, vertiges, phosphènes (mouches volantes), épistaxis.",
                        "Complications : AVC, infarctus du myocarde, insuffisance cardiaque, insuffisance rénale, rétinopathie."
                    )
                ),
                CourseSection(
                    heading = "Traitement & Rôle infirmier",
                    bullets = listOf(
                        "Règles hygiéno-diététiques (RHD) : régime hyposodé (< 6 g/j), activité physique, arrêt tabac, perte de poids.",
                        "Classes médicamenteuses : IEC/ARA2, inhibiteurs calciques, diurétiques thiazidiques, bêtabloquants.",
                        "Surveillance : profil tensionnel, poids, ionogramme/créatinine (sous IEC/diurétiques), observance stricte (ne jamais arrêter brutalement)."
                    )
                )
            ),
            essentialTakeaway = "Une HTA ≥ 180/110 mmHg associée à des signes neuro-sensoriels, une douleur thoracique ou une dyspnée est une urgence hypertensive nécessitant un avis médical immédiat."
        ),
        NursingCourse(
            id = "cours_patho_diabete",
            title = "Diabète Sucré (Type 1 & Type 2)",
            subtitle = "Hyperglycémie chronique & prévention des complications aiguës",
            category = CourseCategory.PATHOLOGIES,
            readingTimeMinutes = 6,
            objectives = listOf(
                "Différencier diabète de type 1 et diabète de type 2.",
                "Reconnaître les signes cardinaux et les urgences (hypoglycémie, acidocétose).",
                "Maîtriser l'éducation à l'insulinothérapie et la surveillance du pied diabétique."
            ),
            sections = listOf(
                CourseSection(
                    heading = "Critères diagnostiques & Types",
                    bullets = listOf(
                        "Type 1 (auto-immun, sujet jeune) : carence absolue en insuline → insulinothérapie vitale à vie.",
                        "Type 2 (insulinorésistance, adulte/surpoids) : RHD + antidiabétiques oraux (Metformine, etc.) ± insuline.",
                        "Syndrome cardinal : polyurie, polydipsie, polyphagie, amaigrissement, asthénie."
                    ),
                    keyValues = listOf(
                        ClinicalKeyValue("Glycémie à jeun (2 fois)", "≥ 1,26 g/L (7,0 mmol/L)"),
                        ClinicalKeyValue("Glycémie aléatoire + signes", "≥ 2,00 g/L (11,1 mmol/L)"),
                        ClinicalKeyValue("HbA1c diagnostique", "≥ 6,5 % (cible < 7,0 %)")
                    )
                ),
                CourseSection(
                    heading = "Complications aiguës (Urgences)",
                    bullets = listOf(
                        "Hypoglycémie (< 0,70 g/L) : sueurs, tremblements, faim, pâleur, confusion, coma → resucrage immédiat.",
                        "Acidocétose diabétique : hyperglycémie > 2,5 g/L + cétonurie/cétonémie + dyspnée de Kussmaul + haleine acétonique."
                    )
                ),
                CourseSection(
                    heading = "Rôle infirmier & Éducation",
                    bullets = listOf(
                        "Surveillance glycémique capillaire (Dextro) et rotation des sites d'injection d'insuline (éviter lipodystrophies).",
                        "Examen quotidien des pieds (sensibilité, plaies, mycoses) ; ne jamais marcher pieds nus.",
                        "Conserver les stylos d'insuline non ouverts au réfrigérateur (2–8 °C) ; en cours à température ambiante (< 28 jours)."
                    )
                )
            ),
            essentialTakeaway = "Devant toute glycémie > 2,50 g/L chez un diabétique, rechercher systématiquement la cétonurie (bandelette urinaire) ou la cétonémie capillaire."
        ),
        NursingCourse(
            id = "cours_patho_ic",
            title = "Insuffisance Cardiaque",
            subtitle = "Défaillance de la pompe cardiaque gauche et droite",
            category = CourseCategory.PATHOLOGIES,
            readingTimeMinutes = 5,
            objectives = listOf(
                "Distinguer les signes d'insuffisance cardiaque gauche et droite.",
                "Identifier les facteurs de décompensation aiguë (OAP).",
                "Mettre en place la surveillance infirmière (poids, diurèse, œdèmes)."
            ),
            sections = listOf(
                CourseSection(
                    heading = "Signes cliniques (Gauche vs Droite)",
                    bullets = listOf(
                        "IC Gauche (stase pulmonaire) : dyspnée d'effort puis de repos, orthopnée, toux nocturne, râles crépitants, évolution possible vers l'OAP.",
                        "IC Droite (stase veineuse systémique) : œdèmes des membres inférieurs (signe du godet), turgescence jugulaire, hépatomégalie, prise de poids rapide."
                    ),
                    keyValues = listOf(
                        ClinicalKeyValue("Marqueur biologique clé", "BNP / NT-proBNP élevé"),
                        ClinicalKeyValue("Alerte prise de poids", "+2 kg en 2 – 3 jours"),
                        ClinicalKeyValue("Position de confort", "Demi-assise (jambes pendantes si OAP)")
                    )
                ),
                CourseSection(
                    heading = "Facteurs de décompensation & Soins",
                    bullets = listOf(
                        "Causes fréquentes : écart de régime salé, oubli de traitement, infection, trouble du rythme (FA), HTA non contrôlée.",
                        "Traitement : diurétiques (Furosémide), IEC/ARA2, bêtabloquants, restriction hydrosodée, O₂ si hypoxie.",
                        "Surveillance infirmière : poids quotidien (même heure, à jeun), diurèse / bilan E-S, SpO₂, TA, FC, ionogramme (kaliémie sous diurétiques !)."
                    )
                )
            ),
            essentialTakeaway = "Rappelez la règle d'or au patient insuffisant cardiaque : pesée quotidienne + régime pauvre en sel + alerter en cas d'essoufflement accru ou d'œdèmes."
        ),
        NursingCourse(
            id = "cours_patho_asthme",
            title = "Asthme & Crise d'asthme",
            subtitle = "Obstruction bronchique inflammatoire et réversible",
            category = CourseCategory.PATHOLOGIES,
            readingTimeMinutes = 4,
            objectives = listOf(
                "Reconnaître une crise d'asthme simple versus un asthme aigu grave.",
                "Connaître le traitement de crise et de fond.",
                "Éduquer le patient à la bonne utilisation de l'inhalateur."
            ),
            sections = listOf(
                CourseSection(
                    heading = "Signes cliniques & Gravité",
                    bullets = listOf(
                        "Crise simple : dyspnée sifflante (expiratoire), toux sèche, oppression thoracique, parole conservée.",
                        "Asthme aigu grave (drapeaux rouges) : difficulté à parler, FR > 30/min, FC > 120 bpm, sueurs, cyanose, silence auscultatoire, SpO₂ < 90 %."
                    ),
                    keyValues = listOf(
                        ClinicalKeyValue("Traitement de crise", "β2-mimétique rapide (Salbutamol / Ventoline)"),
                        ClinicalKeyValue("Traitement de fond", "Corticoïdes inhalés (anti-inflammatoire)"),
                        ClinicalKeyValue("Cible SpO₂", "94 – 98 %")
                    )
                ),
                CourseSection(
                    heading = "Conduite infirmière",
                    bullets = listOf(
                        "Installer immédiatement en position demi-assise ou assise, rassurer (l'anxiété aggrave le bronchospasme).",
                        "Administrer les nébulisations / aérosols prescrits (chambre d'inhalation si besoin) + O₂ selon SpO₂.",
                        "Surveiller FR, SpO₂, FC, débit expiratoire de pointe (DEP / Peak Flow) et coloration.",
                        "Éducation : rincer la bouche après corticoïde inhalé (prévention mycose buccale) ; éviter allergènes et tabac."
                    )
                )
            ),
            essentialTakeaway = "Un asthmatique qui ne siffle plus mais s'épuise (silence auscultatoire + somnolence) est en danger vital immédiat : chariot d'urgence et réanimation !"
        ),
        NursingCourse(
            id = "cours_patho_pneumopathie",
            title = "Pneumopathie aiguë communautaire",
            subtitle = "Infection aiguë du parenchyme pulmonaire",
            category = CourseCategory.PATHOLOGIES,
            readingTimeMinutes = 4,
            objectives = listOf(
                "Identifier le tableau clinique typique d'une pneumopathie.",
                "Connaître le bilan initial avant antibiothérapie.",
                "Assurer la surveillance respiratoire et infectieuse."
            ),
            sections = listOf(
                CourseSection(
                    heading = "Signes & Diagnostic",
                    bullets = listOf(
                        "Début souvent brutal : fièvre élevée (> 38,5 °C), frissons, toux, expectorations purulentes, douleur thoracique latérale (point de côté).",
                        "Dyspnée, polypnée, foyer de râles crépitants à l'auscultation.",
                        "Examens : radiographie thoracique (opacité alvéolaire), NFS (hyperleucocytose à PNN), CRP, hémocultures si fièvre ≥ 38,5 °C."
                    )
                ),
                CourseSection(
                    heading = "Traitement & Surveillance infirmière",
                    bullets = listOf(
                        "Antibiothérapie probabiliste (ex : Amoxicilline / Amox-Ac. clavulanique) débutée sans retard après prélèvements.",
                        "Position demi-assise, oxygénothérapie si SpO₂ < 92–94 %, antipyrétiques (Paracétamol), hydratation.",
                        "Surveiller courbe thermique, FR, SpO₂, aspect des crachats, conscience (surtout sujet âgé : confusion fréquente !)."
                    )
                )
            ),
            essentialTakeaway = "Chez le sujet âgé, une pneumopathie peut se présenter sans fièvre franche, mais avec une simple confusion, chute ou perte d'appétit."
        ),
        NursingCourse(
            id = "cours_patho_infection_urinaire",
            title = "Infection urinaire & Pyélonéphrite",
            subtitle = "Cystite simple versus infection haute fébrile",
            category = CourseCategory.PATHOLOGIES,
            readingTimeMinutes = 4,
            objectives = listOf(
                "Distinguer cystite (basse) et pyélonéphrite aiguë (haute).",
                "Réaliser correctement un ECBU dans des conditions aseptiques.",
                "Surveiller les signes de sepsis urinaire."
            ),
            sections = listOf(
                CourseSection(
                    heading = "Cystite vs Pyélonéphrite aiguë (PNA)",
                    bullets = listOf(
                        "Cystite : brûlures mictionnelles, pollakiurie, impériosités, urines troubles, SANS fièvre ni douleur lombaire.",
                        "Pyélonéphrite aiguë : signes urinaires + fièvre élevée (> 38,5 °C) + frissons + douleur lombaire unilatérale (signe de Giordano positif)."
                    ),
                    keyValues = listOf(
                        ClinicalKeyValue("Bandelette urinaire (BU)", "Leucocytes (+) et/ou Nitrites (+)"),
                        ClinicalKeyValue("Examen clé", "ECBU (avant toute antibiothérapie !)"),
                        ClinicalKeyValue("Germe le plus fréquent", "Escherichia coli (E. coli)")
                    )
                ),
                CourseSection(
                    heading = "Rôle infirmier",
                    bullets = listOf(
                        "Recueil ECBU : toilette intime préalable, urines du milieu de jet dans flacon stérile, acheminement rapide (< 2 h).",
                        "Encourager une hydratation abondante (1,5–2 L/j sauf contre-indication) et des mictions régulières.",
                        "Dans la PNA : antipyrétiques, antalgiques, antibiothérapie IV/PO prescrite, surveillance TA/FC/diurèse (risque de choc septique)."
                    )
                )
            ),
            essentialTakeaway = "Toujours réaliser la bandelette urinaire et l'ECBU AVANT la première dose d'antibiotique pour ne pas négativer la culture."
        ),
        NursingCourse(
            id = "cours_patho_ir",
            title = "Insuffisance Rénale (IRA & IRC)",
            subtitle = "Altération aiguë ou chronique de la fonction de filtration",
            category = CourseCategory.PATHOLOGIES,
            readingTimeMinutes = 5,
            objectives = listOf(
                "Reconnaître les signes cliniques et biologiques de l'insuffisance rénale.",
                "Identifier la complication vitale majeure : l'hyperkaliémie.",
                "Protéger le capital veineux chez le patient en IRC."
            ),
            sections = listOf(
                CourseSection(
                    heading = "IRA vs IRC & Bilan",
                    bullets = listOf(
                        "IRA (aiguë, souvent réversible) : fonctionnelle (déshydratation, choc), organique (néphrotoxiques, infection), ou obstructive (calcul, adénome prostate).",
                        "IRC (chronique, irréversible) : principales causes = diabète et HTA. Évolution vers la dialyse."
                    ),
                    keyValues = listOf(
                        ClinicalKeyValue("Créatinine élevée", "> 110 µmol/L (> 13 mg/L)"),
                        ClinicalKeyValue("Alerte Kaliémie (K⁺)", "> 5,5 – 6,0 mmol/L → ECG immédiat"),
                        ClinicalKeyValue("Diurèse d'alarme", "< 500 mL/24h (oligurie)")
                    )
                ),
                CourseSection(
                    heading = "Surveillance & Précautions infirmières",
                    bullets = listOf(
                        "Bilan entrées/sorties strict, pesée quotidienne, recherche d'œdèmes et d'OAP.",
                        "Surveiller les médicaments néphrotoxiques (AINS, aminosides, produits de contraste iodés).",
                        "Chez le patient dialysé : NE JAMAIS piquer ni prendre la TA sur le bras porteur d'une fistule artério-veineuse (FAV) !"
                    )
                )
            ),
            essentialTakeaway = "L'hyperkaliémie sévère menace d'arrêt cardiaque par fibrillation ventriculaire : toujours vérifier la kaliémie et réaliser un ECG sur prescription."
        ),
        NursingCourse(
            id = "cours_patho_avc",
            title = "Accident Vasculaire Cérébral (AVC)",
            subtitle = "Ischémique (80 %) ou hémorragique (20 %) — Urgence absolue",
            category = CourseCategory.PATHOLOGIES,
            readingTimeMinutes = 5,
            objectives = listOf(
                "Dépister immédiatement un AVC grâce aux signes FAST.",
                "Noter l'heure exacte d'apparition des symptômes.",
                "Prévenir les complications immédiates (fausse route, hypoglycémie)."
            ),
            sections = listOf(
                CourseSection(
                    heading = "Signes d'alerte (Méthode FAST)",
                    bullets = listOf(
                        "F (Face) : asymétrie du visage / bouche déviée.",
                        "A (Arm) : faiblesse ou paralysie d'un bras ou d'une jambe (hémiplégie).",
                        "S (Speech) : trouble de la parole (aphasie, dysarthrie).",
                        "T (Time) : NOTER L'HEURE DU DÉBUT — chaque minute compte pour la thrombolyse !"
                    )
                ),
                CourseSection(
                    heading = "Conduite infirmière initiale",
                    bullets = listOf(
                        "Glycémie capillaire immédiate (éliminer une hypoglycémie imitant un AVC).",
                        "Patient à jeun STRICT (risque majeur de fausse route !), tête surélevée à 30°.",
                        "Monitorer TA, FC, SpO₂, température et score de Glasgow (NE PAS faire baisser brutalement la TA sauf ordre médical).",
                        "Poser une VVP du côté SAIN (jamais du côté hémiplégique) et préparer scanner cérébral en urgence."
                    )
                )
            ),
            essentialTakeaway = "Un AVC suspecté impose : 1) Heure exacte du début, 2) Glycémie capillaire, 3) Patient à jeun strict, 4) Scanner cérébral immédiat."
        ),
        NursingCourse(
            id = "cours_patho_anemie",
            title = "Anémie",
            subtitle = "Baisse de l'hémoglobine sous les valeurs normales",
            category = CourseCategory.PATHOLOGIES,
            readingTimeMinutes = 4,
            objectives = listOf(
                "Connaître les seuils d'hémoglobine définissant l'anémie.",
                "Reconnaître les signes fonctionnels et de gravité.",
                "Surveiller le patient avant et pendant une transfusion sanguine."
            ),
            sections = listOf(
                CourseSection(
                    heading = "Seuils biologiques & Signes cliniques",
                    bullets = listOf(
                        "Signes : pâleur cutanéo-muqueuse (conjonctives), asthénie, dyspnée d'effort, vertiges, tachycardie, bourdonnements d'oreilles.",
                        "Classification selon VGM : microcytaire (< 80 fL : carence martiale), normocytaire (80–100 fL : hémorragie), macrocytaire (> 100 fL : carence B12/folates)."
                    ),
                    keyValues = listOf(
                        ClinicalKeyValue("Homme adulte", "Hb < 13 g/dL"),
                        ClinicalKeyValue("Femme adulte", "Hb < 12 g/dL"),
                        ClinicalKeyValue("Femme enceinte", "Hb < 11 g/dL")
                    )
                ),
                CourseSection(
                    heading = "Conduite & Surveillance infirmière",
                    bullets = listOf(
                        "Rechercher un saignement extériorisé ou occulte (méléna, rectorragie, métrorragies).",
                        "Surveiller TA, FC, SpO₂, tolérance à l'effort (prévention des chutes / hypotension).",
                        "Si transfusion de CGR prescrite : contrôle ultime pré-transfusionnel au lit du patient + constantes avant, à 15 min et à la fin."
                    )
                )
            ),
            essentialTakeaway = "Toute intolérance clinique d'une anémie (douleur thoracique, dyspnée de repos, confusion, hypotension) indique une urgence médicale/transfusionnelle."
        ),
        NursingCourse(
            id = "cours_patho_deshydratation",
            title = "Déshydratation & Gastro-entérite aiguë",
            subtitle = "Pertes hydro-électrolytiques & réhydratation sécurisée",
            category = CourseCategory.PATHOLOGIES,
            readingTimeMinutes = 4,
            objectives = listOf(
                "Distinguer déshydratation extracellulaire et intracellulaire.",
                "Reconnaître les signes de gravité chez le nourrisson et le sujet âgé.",
                "Appliquer le protocole de réhydratation (SRO ou IV)."
            ),
            sections = listOf(
                CourseSection(
                    heading = "Signes cliniques de déshydratation",
                    bullets = listOf(
                        "Extracellulaire : pli cutané persistant, yeux cernés/enfoncés, hypotonie des globes oculaires, hypotension, tachycardie, oligurie.",
                        "Intracellulaire : soif intense, sécheresse des muqueuses buccales, fièvre, confusion.",
                        "Chez le nourrisson : dépression de la fontanelle antérieure, pleurs sans larmes, perte de poids > 5–10 %."
                    ),
                    keyValues = listOf(
                        ClinicalKeyValue("Perte légère", "< 5 % du poids corporel"),
                        ClinicalKeyValue("Perte modérée", "5 – 10 % du poids corporel"),
                        ClinicalKeyValue("Perte sévère (choc)", "> 10 % → remplissage IV urgent")
                    )
                ),
                CourseSection(
                    heading = "Prise en charge & Surveillance",
                    bullets = listOf(
                        "Privilégier la réhydratation orale par SRO (Sels de Réhydratation Orale) par petites quantités répétées si pas de vomissements incoercibles.",
                        "Si voie IV : perfusion prescrite (NaCl 0,9 % ou Ringer Lactate), bilan électrolytique (Na⁺, K⁺, urée, créatinine).",
                        "Précautions contact (SHA/savon, surblouse) si gastro-entérite infectieuse ; pesée quotidienne et surveillance des selles/diurèse."
                    )
                )
            ),
            essentialTakeaway = "Chez le nourrisson comme chez la personne âgée, la perte de poids est le reflet le plus fidèle de la déshydratation."
        )
    )
}
