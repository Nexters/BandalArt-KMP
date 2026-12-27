/*
 * Copyright 2026 easyhooon
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.nexters.bandalart.core.domain.template

internal val spanishTemplates: List<BandalartTemplate> =
    listOf(
        BandalartTemplate(
            id = BandalartTemplateId.NEW_YEAR_GOALS_V1,
            title = "Metas de Año Nuevo",
            summary = "Salud, retos, relaciones y diario",
            profileEmoji = "🎯",
            subGoals =
                listOf(
                    subGoal("Salud", "Chequeo médico", "Revisión dental", "Dejar un mal hábito"),
                    subGoal(
                        "Retos",
                        "Escribir lista de deseos",
                        "Cumplir un gran deseo",
                        "Empezar un pasatiempo",
                        "Probar algo nuevo",
                        "Viajar a solas",
                    ),
                    subGoal("Relaciones", "Llamar a la familia", "Quedar con amigos", "Dar las gracias más", "Escribir una carta"),
                    subGoal("Diario", "Elegir palabra del año", "Foto cada mes", "Repasar el año", "Carta a mi yo futuro"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.JOB_PREPARATION_V1,
            title = "Búsqueda de empleo",
            summary = "De la estrategia a la entrevista",
            profileEmoji = "💼",
            subGoals =
                listOf(
                    subGoal("Estrategia", "Definir puesto ideal", "Listar empresas", "Organizar fechas"),
                    subGoal("Documentos", "Actualizar currículum", "Redactar carta", "Revisar portafolio"),
                    subGoal("Habilidades", "Estudiar competencias", "Practicar pruebas", "Ordenar logros"),
                    subGoal("Entrevistas", "Preparar respuestas", "Hacer simulacros", "Preparar preguntas"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.WORKOUT_HABIT_V1,
            title = "Hábito de ejercicio",
            summary = "Entreno, recuperación y registro",
            profileEmoji = "💪",
            subGoals =
                listOf(
                    subGoal("Plan", "Fijar días por semana", "Reservar horario", "Preparar ropa deportiva"),
                    subGoal("Fuerza", "Tren inferior", "Tren superior", "Trabajo de core"),
                    subGoal("Cardio", "Caminar o correr", "Registrar pulso", "Revisar distancia"),
                    subGoal("Recuperación", "Estirar a diario", "Cuidar el sueño", "Anotar sensaciones"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.STUDY_PLAN_V1,
            title = "Plan de estudio",
            summary = "Metas, conceptos, repaso y práctica",
            profileEmoji = "📚",
            subGoals =
                listOf(
                    subGoal("Objetivos", "Confirmar examen", "Dividir temario", "Fijar metas semanales"),
                    subGoal("Conceptos", "Leer el temario", "Resumir ideas clave", "Marcar dudas"),
                    subGoal("Repaso", "Cuaderno de errores", "Repaso semanal", "Revisar memoria"),
                    subGoal("Práctica", "Hacer exámenes previos", "Practicar con tiempo", "Reforzar puntos débiles"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.MONEY_HABIT_V1,
            title = "Hábitos financieros",
            summary = "Presupuesto, ahorro e inversión",
            profileEmoji = "💰",
            subGoals =
                listOf(
                    subGoal("Presupuesto", "Fijar presupuesto", "Revisar gastos fijos", "Anotar gastos semanales"),
                    subGoal("Ahorro", "Meta de ahorro", "Ahorro automático", "Fondo de emergencia"),
                    subGoal("Inversión", "Definir principios", "Estudiar activos", "Evaluar riesgo"),
                    subGoal("Revisión", "Cierre mensual", "Registrar patrimonio", "Ajustar próximo mes"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.TRAVEL_PLAN_V1,
            title = "Plan de viaje",
            summary = "Itinerario, reservas y equipaje",
            profileEmoji = "🧳",
            subGoals =
                listOf(
                    subGoal("Itinerario", "Elegir fechas", "Guardar lugares", "Ordenar rutas"),
                    subGoal("Reservas", "Reservar transporte", "Reservar alojamiento", "Revisar entradas"),
                    subGoal("Equipaje", "Documentos clave", "Ropa y aseo", "Cargadores y adaptador"),
                    subGoal("Destino", "Presupuesto y cambio", "Ver transporte local", "Contactos de emergencia"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.HEALTHY_EATING_V1,
            title = "Alimentación sana",
            summary = "Menú, compras, agua y registro",
            profileEmoji = "🥗",
            subGoals =
                listOf(
                    subGoal("Menú", "Planear menú semanal", "Horarios de comida", "Limitar comidas fuera"),
                    subGoal("Compras", "Lista del súper", "Preparar verduras", "Llevar comida"),
                    subGoal("Reducir", "Menos bebidas dulces", "Menos cenas tardías", "Menos comida a domicilio"),
                    subGoal("Constancia", "Beber más agua", "Registrar comidas", "Revisar la semana"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.READING_HABIT_V1,
            title = "Hábito de lectura",
            summary = "Elegir libros, notas y compartir",
            profileEmoji = "📖",
            subGoals =
                listOf(
                    subGoal("Elegir libros", "Lista de lectura", "Libro del mes", "Ir a la biblioteca"),
                    subGoal("Tiempo", "Leer 20 min al día", "Leer antes de dormir", "Leer en trayectos"),
                    subGoal("Notas", "Guardar citas", "Reseña de una línea", "Lista de leídos"),
                    subGoal("Compartir", "Recomendar un libro", "Club de lectura", "Comentar lecturas"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.HOME_ORGANIZING_V1,
            title = "Orden en casa",
            summary = "Despejar, guardar, limpiar y mantener",
            profileEmoji = "🧹",
            subGoals =
                listOf(
                    subGoal("Despejar", "Donar ropa sin uso", "Revisar caducidades", "Vender lo que sobra"),
                    subGoal("Orden", "Lugar para cada cosa", "Un cajón a la vez", "Poner etiquetas"),
                    subGoal("Limpieza", "Limpiar el baño", "Limpiar la nevera", "Limpiar ventanas"),
                    subGoal("Mantener", "Ordenar 10 min al día", "Entra uno, sale uno", "Revisión por temporada"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.DAILY_ROUTINE_V1,
            title = "Rutina diaria",
            summary = "Ritmo constante de mañana a noche",
            profileEmoji = "⏰",
            subGoals =
                listOf(
                    subGoal("Mañana", "Despertar a igual hora", "Hacer la cama", "Definir tareas del día"),
                    subGoal("Día", "Primero lo importante", "Paseo tras comer", "Tomar pausas breves"),
                    subGoal("Tarde", "Lavar platos al acabar", "Preparar mañana", "Repasar el día"),
                    subGoal("Descanso", "Sin móvil al dormir", "Oscurecer el cuarto", "Ducha tibia"),
                ),
        ),
    )

internal val germanTemplates: List<BandalartTemplate> =
    listOf(
        BandalartTemplate(
            id = BandalartTemplateId.NEW_YEAR_GOALS_V1,
            title = "Neujahrsziele",
            summary = "Gesundheit, Neues, Kontakte & Rückblick",
            profileEmoji = "🎯",
            subGoals =
                listOf(
                    subGoal("Gesundheit", "Gesundheits-Check", "Zahnarztbesuch", "Schlechte Gewohnheit ab"),
                    subGoal(
                        "Neues wagen",
                        "Wunschliste schreiben",
                        "Einen Wunsch erfüllen",
                        "Neues Hobby starten",
                        "Etwas Neues testen",
                        "Alleine verreisen",
                    ),
                    subGoal("Kontakte", "Familie anrufen", "Freunde treffen", "Öfter Danke sagen", "Handgeschriebener Brief"),
                    subGoal("Rückblick", "Wort des Jahres wählen", "Foto jeden Monat", "Jahresrückblick", "Brief ans Zukunfts-Ich"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.JOB_PREPARATION_V1,
            title = "Jobvorbereitung",
            summary = "Von der Strategie bis zum Gespräch",
            profileEmoji = "💼",
            subGoals =
                listOf(
                    subGoal("Strategie", "Wunschrolle festlegen", "Firmenliste erstellen", "Fristen planen"),
                    subGoal("Unterlagen", "Lebenslauf aktualisieren", "Anschreiben entwerfen", "Portfolio prüfen"),
                    subGoal("Kompetenz", "Kernkompetenzen üben", "Aufgaben trainieren", "Beispiele sammeln"),
                    subGoal("Gespräche", "Antworten vorbereiten", "Probeinterview führen", "Fragen notieren"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.WORKOUT_HABIT_V1,
            title = "Sportroutine",
            summary = "Training, Erholung & Fortschritt",
            profileEmoji = "💪",
            subGoals =
                listOf(
                    subGoal("Trainingsplan", "Wochenziel setzen", "Trainingszeit blocken", "Sportzeug bereitlegen"),
                    subGoal("Kraft", "Unterkörper-Training", "Oberkörper-Training", "Core-Training"),
                    subGoal("Ausdauer", "Gehen oder Laufen", "Puls dokumentieren", "Wochendistanz prüfen"),
                    subGoal("Erholung", "Täglich dehnen", "Schlafzeiten einhalten", "Körpergefühl notieren"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.STUDY_PLAN_V1,
            title = "Lernplan",
            summary = "Ziele, Stoff, Wiederholung & Praxis",
            profileEmoji = "📚",
            subGoals =
                listOf(
                    subGoal("Zielplanung", "Prüfungstermin prüfen", "Lernstoff aufteilen", "Wochenziele setzen"),
                    subGoal("Grundlagen", "Lehrbuch durcharbeiten", "Kernpunkte notieren", "Unklares markieren"),
                    subGoal("Wiederholen", "Fehlerheft führen", "Wöchentlich prüfen", "Lernstoff abfragen"),
                    subGoal("Praxis", "Altklausuren lösen", "Unter Zeitdruck üben", "Schwächen ausgleichen"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.MONEY_HABIT_V1,
            title = "Finanzroutine",
            summary = "Budget, Sparen & Investieren im Blick",
            profileEmoji = "💰",
            subGoals =
                listOf(
                    subGoal("Budget", "Monatsbudget festlegen", "Fixkosten prüfen", "Ausgaben wöchentlich"),
                    subGoal("Sparen", "Sparziel definieren", "Dauerauftrag einrichten", "Notgroschen aufbauen"),
                    subGoal("Investieren", "Anlageregeln notieren", "Anlagen kennenlernen", "Risiko einschätzen"),
                    subGoal("Überblick", "Monatsabschluss", "Vermögen erfassen", "Nächsten Monat planen"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.TRAVEL_PLAN_V1,
            title = "Reiseplanung",
            summary = "Route, Buchungen, Packen & vor Ort",
            profileEmoji = "🧳",
            subGoals =
                listOf(
                    subGoal("Route", "Reisezeit festlegen", "Orte speichern", "Tagesroute planen"),
                    subGoal("Buchungen", "Anreise buchen", "Unterkunft buchen", "Tickets prüfen"),
                    subGoal("Packen", "Wichtige Dokumente", "Kleidung & Pflege", "Ladekabel & Adapter"),
                    subGoal("Vor Ort", "Budget & Währung", "Nahverkehr prüfen", "Notfallkontakte sichern"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.HEALTHY_EATING_V1,
            title = "Gesund essen",
            summary = "Planen, Einkaufen, Trinken & Tracking",
            profileEmoji = "🥗",
            subGoals =
                listOf(
                    subGoal("Essensplan", "Wochenplan erstellen", "Essenszeiten einhalten", "Auswärts begrenzen"),
                    subGoal("Einkauf", "Einkaufsliste schreiben", "Gemüse vorbereiten", "Lunchbox packen"),
                    subGoal("Reduzieren", "Weniger Süßgetränke", "Weniger Spätsnacks", "Weniger Lieferessen"),
                    subGoal("Dranbleiben", "Regelmäßig Wasser", "Mahlzeiten notieren", "Woche reflektieren"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.READING_HABIT_V1,
            title = "Leseroutine",
            summary = "Auswahl, Lesezeit, Notizen & Austausch",
            profileEmoji = "📖",
            subGoals =
                listOf(
                    subGoal("Buchauswahl", "Leseliste anlegen", "Buch des Monats wählen", "Bibliothek besuchen"),
                    subGoal("Lesezeit", "20 Min. täglich lesen", "Vor dem Schlafen lesen", "Unterwegs lesen"),
                    subGoal("Notizen", "Zitate festhalten", "Kurzfazit schreiben", "Gelesen-Liste pflegen"),
                    subGoal("Austausch", "Buch empfehlen", "Lesekreis beitreten", "Eindrücke teilen"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.HOME_ORGANIZING_V1,
            title = "Zuhause ordnen",
            summary = "Ausmisten, Ordnen, Putzen & Halten",
            profileEmoji = "🧹",
            subGoals =
                listOf(
                    subGoal("Ausmisten", "Alte Kleidung spenden", "Haltbarkeit prüfen", "Ungenutztes verkaufen"),
                    subGoal("Ordnung", "Fester Platz pro Ding", "Schublade für Schublade", "Etiketten anbringen"),
                    subGoal("Putzen", "Bad reinigen", "Kühlschrank säubern", "Fensterrahmen wischen"),
                    subGoal("Beibehalten", "10 Min. täglich räumen", "Eins rein, eins raus", "Saisonaler Check"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.DAILY_ROUTINE_V1,
            title = "Tagesroutine",
            summary = "Klarer Rhythmus von früh bis spät",
            profileEmoji = "⏰",
            subGoals =
                listOf(
                    subGoal("Morgen", "Feste Aufstehzeit", "Bett machen", "Tagesaufgaben planen"),
                    subGoal("Tag", "Wichtigstes zuerst", "Spaziergang mittags", "Kurze Pausen machen"),
                    subGoal("Abend", "Geschirr gleich spülen", "Morgen vorbereiten", "Tag reflektieren"),
                    subGoal("Schlaf", "Handy vorm Bett weg", "Zimmer abdunkeln", "Warm duschen"),
                ),
        ),
    )

internal val frenchTemplates: List<BandalartTemplate> =
    listOf(
        BandalartTemplate(
            id = BandalartTemplateId.NEW_YEAR_GOALS_V1,
            title = "Objectifs de l'année",
            summary = "Santé, défis, proches et journal",
            profileEmoji = "🎯",
            subGoals =
                listOf(
                    subGoal("Santé", "Bilan de santé", "Visite dentiste", "Laisser une habitude"),
                    subGoal("Défis", "Liste d'envies", "Réaliser un rêve", "Nouveau loisir", "Essayer du nouveau", "Voyager en solo"),
                    subGoal("Proches", "Appeler la famille", "Voir des amis", "Dire merci souvent", "Écrire une lettre"),
                    subGoal("Journal", "Mot de l'année", "Photo chaque mois", "Bilan de fin d'année", "Lettre à moi futur"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.JOB_PREPARATION_V1,
            title = "Recherche d'emploi",
            summary = "De la stratégie aux entretiens",
            profileEmoji = "💼",
            subGoals =
                listOf(
                    subGoal("Stratégie", "Définir le poste visé", "Lister les entreprises", "Suivre les échéances"),
                    subGoal("Dossier", "Mettre à jour le CV", "Lettre de motivation", "Revoir le portfolio"),
                    subGoal("Compétences", "Réviser les bases", "S'exercer aux tests", "Structurer ses cas"),
                    subGoal("Entretiens", "Préparer les réponses", "Entretiens blancs", "Préparer ses questions"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.WORKOUT_HABIT_V1,
            title = "Routine sportive",
            summary = "Sport, récupération et suivi",
            profileEmoji = "💪",
            subGoals =
                listOf(
                    subGoal("Planning", "Fixer les séances", "Bloquer le créneau", "Préparer sa tenue"),
                    subGoal("Renforcement", "Bas du corps", "Haut du corps", "Gainage"),
                    subGoal("Cardio", "Marche ou course", "Suivre le rythme", "Distance hebdo"),
                    subGoal("Récupération", "S'étirer chaque jour", "Soigner le sommeil", "Noter sa forme"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.STUDY_PLAN_V1,
            title = "Plan d'étude",
            summary = "Objectifs, cours, révisions et pratique",
            profileEmoji = "📚",
            subGoals =
                listOf(
                    subGoal("Cadrage", "Vérifier l'examen", "Découper le programme", "Objectifs de la semaine"),
                    subGoal("Notions", "Lire tout le cours", "Fiches de synthèse", "Noter les blocages"),
                    subGoal("Révisions", "Carnet d'erreurs", "Bilan hebdomadaire", "Tester sa mémoire"),
                    subGoal("Pratique", "Sujets d'annales", "S'entraîner au chrono", "Corriger ses lacunes"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.MONEY_HABIT_V1,
            title = "Finances personnelles",
            summary = "Budget, épargne et investissement",
            profileEmoji = "💰",
            subGoals =
                listOf(
                    subGoal("Budget", "Budget mensuel", "Vérifier frais fixes", "Noter dépenses hebdo"),
                    subGoal("Épargne", "Objectif d'épargne", "Virement automatique", "Fonds d'urgence"),
                    subGoal("Investir", "Règles d'investissement", "Étudier les actifs", "Évaluer le risque"),
                    subGoal("Suivi", "Bilan fin de mois", "Suivre son patrimoine", "Ajuster le mois suivant"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.TRAVEL_PLAN_V1,
            title = "Préparer un voyage",
            summary = "Itinéraire, réservations et valise",
            profileEmoji = "🧳",
            subGoals =
                listOf(
                    subGoal("Itinéraire", "Choisir les dates", "Lister les lieux", "Organiser le trajet"),
                    subGoal("Réservations", "Réserver transport", "Réserver logement", "Vérifier les billets"),
                    subGoal("Valise", "Papiers essentiels", "Vêtements et toilette", "Chargeurs et adaptateur"),
                    subGoal("Sur place", "Budget et devises", "Transports locaux", "Contacts d'urgence"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.HEALTHY_EATING_V1,
            title = "Manger sainement",
            summary = "Menus, courses, eau et suivi",
            profileEmoji = "🥗",
            subGoals =
                listOf(
                    subGoal("Menus", "Menu de la semaine", "Horaires de repas", "Limiter les sorties"),
                    subGoal("Courses", "Liste de courses", "Préparer des légumes", "Préparer son repas"),
                    subGoal("Réduire", "Limiter boissons sucrées", "Moins de grignotage", "Moins de livraisons"),
                    subGoal("Suivi", "Boire de l'eau souvent", "Noter ses repas", "Bilan de la semaine"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.READING_HABIT_V1,
            title = "Habitude de lecture",
            summary = "Choix, temps, notes et partage",
            profileEmoji = "📖",
            subGoals =
                listOf(
                    subGoal("Choisir", "Liste de lecture", "Livre du mois", "Aller en bibliothèque"),
                    subGoal("Lire", "Lire 20 min par jour", "Lire avant de dormir", "Lire dans les trajets"),
                    subGoal("Notes", "Noter de belles phrases", "Avis en une ligne", "Liste des livres lus"),
                    subGoal("Partager", "Conseiller un livre", "Club de lecture", "Échanger ses avis"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.HOME_ORGANIZING_V1,
            title = "Ranger la maison",
            summary = "Trier, ranger, nettoyer et entretenir",
            profileEmoji = "🧹",
            subGoals =
                listOf(
                    subGoal("Trier", "Donner vieux vêtements", "Vérifier dates limites", "Vendre le superflu"),
                    subGoal("Rangement", "Une place par objet", "Un tiroir à la fois", "Mettre des étiquettes"),
                    subGoal("Ménage", "Nettoyer salle de bain", "Nettoyer le frigo", "Essuyer les fenêtres"),
                    subGoal("Maintenir", "Ranger 10 min par jour", "Un entrant, un sortant", "Tri à chaque saison"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.DAILY_ROUTINE_V1,
            title = "Routine quotidienne",
            summary = "Un rythme régulier du matin au soir",
            profileEmoji = "⏰",
            subGoals =
                listOf(
                    subGoal("Matin", "Lever à heure fixe", "Faire son lit", "Priorités du jour"),
                    subGoal("Journée", "L'essentiel d'abord", "Marche après déjeuner", "Faire des pauses"),
                    subGoal("Soir", "Vaisselle aussitôt", "Préparer demain", "Bilan de la journée"),
                    subGoal("Sommeil", "Sans écran au lit", "Chambre sombre", "Douche tiède"),
                ),
        ),
    )
