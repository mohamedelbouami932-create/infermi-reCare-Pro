package com.example.data.model

object ClinicalProtocolsCatalog {
    val allProtocols: List<ClinicalProtocol> = listOf(
        // --- NORMES BIOLOGIQUES ---
        ClinicalProtocol(
            id = "bio_nfs",
            title = "NFS (Numération Formule Sanguine)",
            subtitle = "Hémogramme adulte • Tube EDTA (bouchon violet)",
            category = ProtocolCategory.NORMES_BIOLOGIQUES,
            summary = "Évaluation des lignées érythrocytaire, leucocytaire et plaquettaire. Prélèvement sur tube EDTA sans garrot prolongé.",
            keyValues = listOf(
                ClinicalKeyValue("Hémoglobine (Homme)", "13,0 – 17,0 g/dL"),
                ClinicalKeyValue("Hémoglobine (Femme)", "12,0 – 16,0 g/dL"),
                ClinicalKeyValue("Hématocrite", "H : 40 – 52 %  |  F : 37 – 47 %"),
                ClinicalKeyValue("VGM", "80 – 100 fL"),
                ClinicalKeyValue("Leucocytes (GB)", "4 000 – 10 000 /mm³ (4 – 10 G/L)"),
                ClinicalKeyValue("PNN (Neutrophiles)", "1 800 – 7 000 /mm³"),
                ClinicalKeyValue("Plaquettes", "150 000 – 400 000 /mm³")
            ),
            steps = listOf(
                "Vérifier l'absence de micro-caillot dans le tube EDTA avant acheminement.",
                "Retourner doucement le tube 8 à 10 fois immédiatement après le prélèvement.",
                "Corréler une baisse d'hémoglobine aux signes cliniques (pâleur, tachycardie, dyspnée)."
            ),
            alerts = listOf(
                "Hb < 7–8 g/dL : seuil critique pouvant indiquer une transfusion selon terrain et protocole.",
                "PNN < 500 /mm³ : agranulocytose fébrile = isolement protecteur & urgence infectieuse.",
                "Plaquettes < 50 000 /mm³ : risque hémorragique majeur (éviter IM et gestes invasifs)."
            )
        ),
        ClinicalProtocol(
            id = "bio_ionogramme",
            title = "Ionogramme Sanguin & Fonction Rénale",
            subtitle = "Électrolytes, Urée, Créatinine • Tube Héparinate de Lithium",
            category = ProtocolCategory.NORMES_BIOLOGIQUES,
            summary = "Bilan hydro-électrolytique et rénal fondamental pour la surveillance des perfusions, diurétiques et états de choc.",
            keyValues = listOf(
                ClinicalKeyValue("Sodium (Na⁺)", "135 – 145 mmol/L"),
                ClinicalKeyValue("Potassium (K⁺)", "3,5 – 5,0 mmol/L"),
                ClinicalKeyValue("Chlore (Cl⁻)", "95 – 105 mmol/L"),
                ClinicalKeyValue("Bicarbonates (HCO₃⁻)", "22 – 26 mmol/L"),
                ClinicalKeyValue("Créatinine sanguine", "60 – 110 µmol/L (7 – 13 mg/L)"),
                ClinicalKeyValue("Urée sanguine", "2,5 – 7,5 mmol/L (0,15 – 0,45 g/L)"),
                ClinicalKeyValue("Protidémie", "65 – 80 g/L")
            ),
            steps = listOf(
                "Éviter le garrot prolongé et le pompage du poing qui faussent la kaliémie (pseudo-hyperkaliémie).",
                "Acheminer rapidement au laboratoire pour éviter l'hémolyse in vitro.",
                "Surveiller la diurèse horaire et la balance entrées/sorties en parallèle."
            ),
            alerts = listOf(
                "K⁺ > 6,0 mmol/L ou < 2,8 mmol/L : risque de troubles du rythme graves — réaliser un ECG immédiat.",
                "Na⁺ < 125 mmol/L : risque d'œdème cérébral et convulsions ; correction lente (< 8-10 mmol/L/24h)."
            )
        ),
        ClinicalProtocol(
            id = "bio_glycemie",
            title = "Glycémie & Bilan Glycémique",
            subtitle = "Capillaire / Veineuse (Tube fluorure gris) & HbA1c",
            category = ProtocolCategory.NORMES_BIOLOGIQUES,
            summary = "Surveillance glycémique à jeun, pré/post-prandiale et dépistage des urgences métaboliques (hypoglycémie, acidocétose).",
            keyValues = listOf(
                ClinicalKeyValue("Glycémie à jeun", "0,70 – 1,10 g/L (3,9 – 6,1 mmol/L)"),
                ClinicalKeyValue("Glycémie post-prandiale (2h)", "< 1,40 g/L (< 7,8 mmol/L)"),
                ClinicalKeyValue("Seuil d'hypoglycémie", "< 0,70 g/L (sévère si < 0,50 g/L)"),
                ClinicalKeyValue("Seuil hyperglycémie critique", "> 2,50 g/L (rechercher cétonurie/cétonémie)"),
                ClinicalKeyValue("HbA1c (normale / cible)", "< 6,0 % (cible diabétique < 7,0 %)")
            ),
            steps = listOf(
                "Pour la glycémie capillaire : faire laver les mains du patient à l'eau et au savon (jamais d'alcool résiduel ni de sucre sur les doigts).",
                "Piquer sur la face latérale de l'extrémité du doigt (zone moins innervée), essuyer la 1ère goutte si nécessaire selon le lecteur.",
                "Tracer systématiquement l'horaire par rapport au repas et à l'injection d'insuline."
            ),
            alerts = listOf(
                "Glycémie > 2,50 g/L chez le diabétique de type 1 : bandelette urinaire ou cétonémie capillaire immédiate.",
                "Ne jamais administrer d'insuline rapide sans vérifier l'alimentation effective du patient."
            )
        ),
        ClinicalProtocol(
            id = "bio_hemostase",
            title = "Hémostase (TP, INR, TCA)",
            subtitle = "Coagulation • Tube Citrate (bouchon bleu) rempli au trait",
            category = ProtocolCategory.NORMES_BIOLOGIQUES,
            summary = "Surveillance des traitements anticoagulants (AVK, HNF), bilan pré-opératoire et dépistage des coagulopathies.",
            keyValues = listOf(
                ClinicalKeyValue("Taux de Prothrombine (TP)", "70 – 100 %"),
                ClinicalKeyValue("INR (sujet sain)", "0,8 – 1,2"),
                ClinicalKeyValue("INR cible sous AVK", "2,0 – 3,0 (2,5 – 3,5 si valve mécanique)"),
                ClinicalKeyValue("TCA (Ratio patient/témoin)", "0,8 – 1,2 (25 – 35 sec)"),
                ClinicalKeyValue("Fibrinogène", "2,0 – 4,0 g/L")
            ),
            steps = listOf(
                "Respecter impérativement le niveau de remplissage exact jusqu'au repère du tube citraté.",
                "Si prélèvement avec ailette à tubulure : utiliser un tube de purge préalable pour chasser l'air de la tubulure.",
                "Comprimer le point de ponction au moins 3 à 5 minutes chez les patients sous anticoagulants."
            ),
            alerts = listOf(
                "INR > 5,0 : risque hémorragique majeur — suspendre la prise d'AVK et prévenir le médecin (Vitamine K selon PM).",
                "Rechercher tout signe hémorragique (gingivorragies, hématurie, méléna, céphalées brutales)."
            )
        ),

        // --- GESTES & SOINS ---
        ClinicalProtocol(
            id = "soin_vvp",
            title = "Pose de Voie Veineuse Périphérique (VVP)",
            subtitle = "Abord veineux périphérique • Asepsie & Traçabilité",
            category = ProtocolCategory.GESTES_SOINS,
            summary = "Cathétérisme d'une veine périphérique pour hydratation, antibiothérapie ou perfusion d'urgence.",
            keyValues = listOf(
                ClinicalKeyValue("24G (Jaune) / 22G (Bleu)", "Pédiatrie, capital veineux fragile"),
                ClinicalKeyValue("20G (Rose)", "Standard adulte (perfusions, ATB)"),
                ClinicalKeyValue("18G (Vert)", "Remplissage, transfusion, bloc opératoire"),
                ClinicalKeyValue("16G (Gris) / 14G (Orange)", "Débit très rapide / Réanimation"),
                ClinicalKeyValue("Durée maximale", "72 à 96 h selon protocole du service")
            ),
            steps = listOf(
                "Hygiène des mains (SHA), repérage veineux (privilégier l'avant-bras non dominant, de distal vers proximal) sans garrot excessif.",
                "Antisepsie cutanée en 4 temps (détersion, rinçage, séchage, antiseptique alcoolique — respecter le temps de séchage complet).",
                "Enfiler des gants non stériles, tendre la peau, insérer le cathéter biseau vers le haut à 15–30° jusqu'au reflux sanguin.",
                "Progresser la canule plastique en maintenant le mandrin fixe, relâcher le garrot, comprimer en amont et retirer le mandrin (conteneur OPCT).",
                "Raccorder le prolongateur purgé, vérifier le reflux et la perméabilité avec NaCl 0,9%, fixer par pansement transparent stérile.",
                "Noter date, heure et calibre sur le pansement et dans le dossier de soins."
            ),
            alerts = listOf(
                "Éviter le bras du côté d'un curage ganglionnaire, d'une fistule artério-veineuse ou d'une hémiplégie.",
                "Retirer immédiatement devant tout signe de phlébite (rougeur, induration, douleur, chaleur) ou d'extravasation."
            )
        ),
        ClinicalProtocol(
            id = "soin_sondage",
            title = "Sondage Urinaire Aseptique",
            subtitle = "Cathétérisme vésical à demeure • Stérilité stricte",
            category = ProtocolCategory.GESTES_SOINS,
            summary = "Mise en place d'une sonde vésicale en système clos pour rétention aiguë d'urines ou surveillance précise de la diurèse.",
            keyValues = listOf(
                ClinicalKeyValue("Calibre standard adulte", "Ch 14 à Ch 18 (Foley silicone/latex)"),
                ClinicalKeyValue("Gonflage ballonnet", "10 mL d'eau PPI stérile uniquement"),
                ClinicalKeyValue("Système clos", "Ne jamais déconnecter sonde et poche")
            ),
            steps = listOf(
                "Effectuer une toilette génito-urinaire soigneuse au savon doux et eau, puis SHA.",
                "Préparer le champ stérile, gants stériles, compresses stériles imprégnées d'antiseptique muqueux, gel lubrifiant stérile et eau PPI.",
                "Réaliser l'antisepsie du méat urinaire (de haut en bas / du centre vers la périphérie) à l'aide de compresses stériles.",
                "Lubrifier l'extrémité de la sonde (chez l'homme : instillation de gel anesthésiant/lubrifiant dans l'urètre) et introduire doucement jusqu'à l'écoulement d'urines.",
                "Enfoncer encore de 2–3 cm puis gonfler le ballonnet avec 10 mL d'eau PPI stérile (jamais de NaCl qui cristallise).",
                "Retirer doucement jusqu'à sentir la butée du ballonnet, fixer la sonde et maintenir la poche sous le niveau de la vessie."
            ),
            alerts = listOf(
                "Ne jamais forcer en cas de résistance (risque de fausse route urétrale) : appeler le médecin.",
                "En cas de rétention aiguë d'urines (> 500 mL) : clamper temporairement pour vidange fractionnée et éviter l'hémorragie a vacuo."
            )
        ),
        ClinicalProtocol(
            id = "soin_gazometrie",
            title = "Gazométrie Artérielle (GdS)",
            subtitle = "Ponction artérielle radiale • Test d'Allen obligatoire",
            category = ProtocolCategory.GESTES_SOINS,
            summary = "Mesure des échanges gazeux (PaO₂, PaCO₂) et de l'équilibre acido-basique (pH, HCO₃⁻) sur seringue héparinée.",
            keyValues = listOf(
                ClinicalKeyValue("pH artériel", "7,35 – 7,45"),
                ClinicalKeyValue("PaCO₂", "35 – 45 mmHg"),
                ClinicalKeyValue("PaO₂", "80 – 100 mmHg (en air ambiant)"),
                ClinicalKeyValue("HCO₃⁻", "22 – 26 mmol/L"),
                ClinicalKeyValue("SaO₂ / Lactates", "SaO₂ > 95 %  |  Lactates < 2 mmol/L")
            ),
            steps = listOf(
                "Réaliser le Test d'Allen modifié pour vérifier la suppléance de l'artère ulnaire (recoloration de la paume < 5–10 sec).",
                "Noter la FiO₂ (air ambiant ou débit O₂ en L/min) et la température corporelle du patient.",
                "Antisepsie cutanée rigoureuse, repérage du pouls radial à deux doigts, ponction à 30–45° biseau vers le haut.",
                "Laisser la seringue héparinée se remplir spontanément par la pression artérielle (1 à 2 mL).",
                "Retirer l'aiguille et exercer une compression manuelle ferme pendant 5 min (10 min si anticoagulants).",
                "Purger immédiatement les bulles d'air, homogénéiser et acheminer au laboratoire (< 15 min, glace si délai)."
            ),
            alerts = listOf(
                "Test d'Allen négatif (recoloration > 10 s) : contre-indication absolue à la ponction radiale de ce côté.",
                "Surveiller la chaleur, coloration et pouls distal de la main après compression."
            )
        ),
        ClinicalProtocol(
            id = "soin_pansement",
            title = "Réfection de Pansement Stérile",
            subtitle = "Technique des 2 pinces • Prévention des ISO",
            category = ProtocolCategory.GESTES_SOINS,
            summary = "Soin aseptique visant à nettoyer une plaie chirurgicale ou chronique, prévenir l'infection et favoriser la cicatrisation.",
            keyValues = listOf(
                ClinicalKeyValue("Règle d'or", "Du plus propre vers le plus sale"),
                ClinicalKeyValue("Pinces", "1 pince patient + 1 pince plateau"),
                ClinicalKeyValue("Nettoyage", "Sérum physiologique (NaCl 0,9 %) en 1ère intention")
            ),
            steps = listOf(
                "Installer le patient confortablement, réaliser une SHA et retirer l'ancien pansement avec des gants non stériles (jeter dans sac DASRI).",
                "Observer la plaie (berges, rougeur, œdème, écoulement, fils/agrafes) et réaliser une nouvelle SHA.",
                "Ouvrir le set stérile sans faute d'asepsie ; verser le NaCl 0,9% (et antiseptique uniquement si indiqué sur PM) sur les compresses.",
                "Avec la pince plateau, saisir une compresse et la tendre à la pince patient (les deux pinces ne se touchent jamais).",
                "Nettoyer d'abord la ligne d'incision ou le centre propre, puis les berges vers l'extérieur en changeant de compresse à chaque passage.",
                "Sécher par tamponnement avec une compresse stérile sèche et appliquer le nouveau pansement stérile occlusif."
            ),
            alerts = listOf(
                "Signaler au chirurgien/médecin : désunion des berges, écoulement purulent, chaleur locale ou fièvre.",
                "Évaluer la douleur avant et pendant le soin (prémédication antalgique si pansement douloureux)."
            )
        ),

        // --- URGENCES ---
        ClinicalProtocol(
            id = "urg_anaphylaxie",
            title = "Choc Anaphylactique",
            subtitle = "Urgence vitale immédiate • Adrénaline IM en 1ère intention",
            category = ProtocolCategory.URGENCES,
            summary = "Réaction d'hypersensibilité systémique sévère mettant en jeu le pronostic vital (atteinte respiratoire et/ou hémodynamique).",
            keyValues = listOf(
                ClinicalKeyValue("Adrénaline IM Adulte", "0,5 mg (0,5 mL de 1 mg/mL)"),
                ClinicalKeyValue("Adrénaline IM Enfant", "0,01 mg/kg (max 0,5 mg)"),
                ClinicalKeyValue("Site d'injection", "Face antéro-latérale de la cuisse (IM)"),
                ClinicalKeyValue("Renouvellement", "Toutes les 5 – 10 min si absence d'amélioration")
            ),
            steps = listOf(
                "Arrêter immédiatement l'exposition à l'allergène suspecté (stopper la perfusion d'antibiotique ou produit de contraste).",
                "Appeler à l'aide / alerter le médecin réanimateur et ramener le chariot d'urgence.",
                "Administrer sans délai l'Adrénaline en IM dans le tiers moyen antéro-latéral de la cuisse.",
                "Installer en décubitus dorsal avec surélévation des membres inférieurs (position demi-assise si dyspnée majeure / œdème laryngé).",
                "Mettre sous O₂ haut débit (masque haute concentration 10–15 L/min) et monitorer TA, FC, SpO₂ en continu.",
                "Poser 1 à 2 VVP de gros calibre et préparer un remplissage par cristalloïdes (NaCl 0,9% 500–1000 mL) + corticoïdes/antihistaminiques en relais sur PM."
            ),
            alerts = listOf(
                "Ne jamais retarder l'Adrénaline IM : les corticoïdes et antihistaminiques sont des traitements de 2ème ligne uniquement.",
                "Surveillance hospitalière prolongée (6 à 24h) pour risque de réaction biphasique."
            )
        ),
        ClinicalProtocol(
            id = "urg_hypoglycemie",
            title = "Hypoglycémie Sévère",
            subtitle = "Glycémie < 0,50 g/L ou troubles neurologiques",
            category = ProtocolCategory.URGENCES,
            summary = "Prise en charge d'urgence d'une neuroglucopénie (confusion, agitation, convulsions, coma) pour prévenir les lésions cérébrales.",
            keyValues = listOf(
                ClinicalKeyValue("Patient conscient", "15 g de sucre oral (3 morceaux / 150 mL jus)"),
                ClinicalKeyValue("Inconscient avec VVP", "20 – 30 mL de G30% en IVD lente"),
                ClinicalKeyValue("Inconscient sans VVP", "Glucagon 1 mg IM ou SC"),
                ClinicalKeyValue("Contrôle glycémique", "À +15 min après resucrage")
            ),
            steps = listOf(
                "Vérifier la glycémie capillaire en urgence devant tout trouble du comportement, sueurs profuses ou coma.",
                "Si patient conscient sans trouble de déglutition : resucrage oral immédiat (15 g de glucides rapides) puis sucre lent.",
                "Si trouble de conscience ou refus/vomissements : NE RIEN DONNER PAR LA BOUCHE (risque d'inhalation), mettre en PLS.",
                "Injecter 20 à 30 mL de Sérum Glucosé à 30% (G30%) en IV lente (sur grosse veine car hypertonique) sur prescription ou protocole d'urgence.",
                "En l'absence d'abord veineux : injecter Glucagon 1 mg en IM ou SC (attention : inefficace si réserves hépatiques épuisées / éthylisme chronique).",
                "Re-contrôler la glycémie à 15 min, relayer par perfusion de G5% ou G10% selon PM pour éviter la récidive."
            ),
            alerts = listOf(
                "Le G30% est très irritant pour les veines : rincer la tubulure au NaCl 0,9% ou G5% après injection.",
                "Rechercher la cause (surdosage insuline/sulfamide, jeûne, sepsis) avant la sortie."
            )
        ),
        ClinicalProtocol(
            id = "urg_oap",
            title = "Œdème Aigu du Poumon (OAP)",
            subtitle = "Détresse respiratoire aiguë • Surcharge pulmonaire",
            category = ProtocolCategory.URGENCES,
            summary = "Inondation alvéolaire aiguë nécessitant une prise en charge rapide pour réduire la précharge, postcharge et corriger l'hypoxémie.",
            keyValues = listOf(
                ClinicalKeyValue("Position", "Assis, jambes pendantes au bord du lit"),
                ClinicalKeyValue("Oxygénothérapie", "Cible SpO₂ 94 – 98 % (88–92 % si BPCO)"),
                ClinicalKeyValue("Diurétique IV", "Furosémide (Lasilix) 40 – 80 mg IVD selon PM"),
                ClinicalKeyValue("Vasodilatateur", "Dérivés nitrés IVSE si PAS > 100–110 mmHg")
            ),
            steps = listOf(
                "Installer immédiatement le patient assis, jambes pendantes (ne JAMAIS l'allonger à plat).",
                "Alerter le médecin, mettre sous O₂ (masque haute concentration ou préparation de VNI) et monitorer TA, FC, FR, SpO₂, scope ECG.",
                "Poser une VVP de sécurité sans lancer de remplissage vasculaire (perfusion garde-veine minimale).",
                "Préparer et administrer sur prescription : Furosémide IV + Dérivés nitrés si pression artérielle systolique conservée.",
                "Réaliser ECG 12 dérivations, bilan sanguin (ionogramme, troponine, BNP, gazométrie) et surveiller la diurèse horaire."
            ),
            alerts = listOf(
                "Contre-indication aux dérivés nitrés si PAS < 95–100 mmHg ou prise récente d'inhibiteurs de PDE5.",
                "Surveiller l'apparition de signes d'épuisement respiratoire (bradypnée, troubles de conscience) nécessitant intubation."
            )
        ),
        ClinicalProtocol(
            id = "urg_acr",
            title = "Arrêt Cardio-Respiratoire (BLS / ALS)",
            subtitle = "Réanimation cardio-pulmonaire • Chaîne de survie",
            category = ProtocolCategory.URGENCES,
            summary = "Inconscience + absence de respiration normale (ou gasps). Débuter la RCP sans délai pour préserver la perfusion cérébrale et coronaire.",
            keyValues = listOf(
                ClinicalKeyValue("Rythme MCE", "100 – 120 compressions / min"),
                ClinicalKeyValue("Profondeur MCE", "5 – 6 cm (relâchement complet)"),
                ClinicalKeyValue("Ratio adultes", "30 compressions : 2 insufflations (ou MCE continu si intubé)"),
                ClinicalKeyValue("Adrénaline ALS", "1 mg IV/IO toutes les 3 – 5 min")
            ),
            steps = listOf(
                "Sécuriser la zone, vérifier l'absence de réponse et évaluer la respiration sur 10 secondes maximum.",
                "Déclencher immédiatement l'alerte vitale (numéro d'urgence interne / SAMU) et demander le chariot d'urgence + DAE.",
                "Débuter immédiatement les compressions thoraciques (centre du thorax, bras tendus, 100–120/min) sur plan dur.",
                "Dès l'arrivée du DAE/défibrillateur : allumer, coller les électrodes (sous-claviculaire droite et axillaire gauche) et suivre l'analyse.",
                "Si rythme choquable (FV / TV sans pouls) : sécuriser (« Personne ne touche ! »), délivrer le choc et reprendre immédiatement le MCE 2 minutes.",
                "En équipe ALS : pose VVP/IO, Adrénaline 1 mg IV/IO (immédiate si rythme non choquable ; après 3ème choc si choquable), Amiodarone 300 mg après 3ème choc."
            ),
            alerts = listOf(
                "Minimiser toute interruption du massage cardiaque (< 5 secondes lors de l'analyse/choc).",
                "Relayer le masseur toutes les 2 minutes pour maintenir la qualité des compressions."
            )
        )
    )
}
