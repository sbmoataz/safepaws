# Génère le rapport PDF. Renseignez les 4 valeurs puis : pip install reportlab && python docs/generer_rapport.py
NOM, PRENOM, GROUPE = "[Votre nom]", "[Votre prénom]", "5ème GL - [A/B/C]"
GITHUB = "[https://github.com/votre-compte/safepaws]"

from reportlab.lib.pagesizes import A4
from reportlab.lib import colors
from reportlab.lib.styles import getSampleStyleSheet
from reportlab.platypus import *
from reportlab.graphics.shapes import Drawing, Rect, String, Line

S = getSampleStyleSheet()
S['BodyText'].fontSize = 10.5; S['BodyText'].leading = 15
story = []
def h(t): story.append(Paragraph(t, S['Heading1']))
def h2(t): story.append(Paragraph(t, S['Heading2']))
def p(t): story.append(Paragraph(t, S['BodyText']))
def bl(*items): story.append(ListFlowable([Paragraph(i, S['BodyText']) for i in items], bulletType='bullet'))
def table(rows, widths):
    c = [[Paragraph(x, S['BodyText']) for x in r] for r in rows]
    story.append(Table(c, colWidths=widths, style=[('GRID', (0,0), (-1,-1), .5, colors.grey),
        ('BACKGROUND', (0,0), (-1,0), colors.HexColor('#dbe9f4')), ('VALIGN', (0,0), (-1,-1), 'TOP')]))

def box(d, x, y, w, title, attrs):
    hh = 18 + 11 * len(attrs) + 6
    d.add(Rect(x, y - hh, w, hh, fillColor=colors.white))
    d.add(Rect(x, y - 18, w, 18, fillColor=colors.HexColor('#dbe9f4')))
    d.add(String(x + w/2, y - 13, title, textAnchor='middle', fontName='Helvetica-Bold', fontSize=9))
    for i, a in enumerate(attrs):
        d.add(String(x + 5, y - 30 - 11*i, a, fontSize=8))
def link(d, x1, y1, x2, y2, label, dashed=False):
    d.add(Line(x1, y1, x2, y2, strokeDashArray=[3, 3] if dashed else None))
    d.add(String((x1+x2)/2, (y1+y2)/2 + 3, label, textAnchor='middle', fontSize=7.5))

story += [Spacer(1, 140), Paragraph("EPI Polytech Sousse - Année universitaire 2026/2027", S['Heading3']), Spacer(1, 40),
    Paragraph("SafePaws", S['Title']), Paragraph("Adoption, familles d'accueil et registre de vaccination<br/>Mini-projet Spring Boot - Microservices", S['Title']), Spacer(1, 120)]
p(f"<b>Nom :</b> {NOM}<br/><b>Prénom :</b> {PRENOM}<br/><b>Groupe :</b> {GROUPE}<br/><b>Code source :</b> {GITHUB}")
story.append(PageBreak())
h("1. Problématique")
p("Les petits refuges suivent souvent animaux, vaccins et familles d'accueil sur des feuilles dispersées : rappels oubliés, cages surpeuplées, demandes mal suivies et historiques médicaux perdus après l'adoption. SafePaws centralise ce cycle de vie, de l'admission à l'adoption.")
h("2. Architecture")
table([["Service", "Port", "Responsabilité"], ["config-service", "8888", "Configuration centralisée"],
    ["discovery-service", "8761", "Annuaire Eureka"], ["gateway-service", "8080", "Routage dynamique et contrôle du JWT"],
    ["auth-service", "8081", "Comptes et JWT"], ["animal-service", "8082", "Animaux, cages, dossiers, vaccins"],
    ["adoption-service", "8083", "Demandes, familles d'accueil, matching"], ["notification-service", "8084", "Notifications et e-mails"]], [120, 45, 285])
p("Java 21, Spring Boot 4.2.0, Spring Cloud 2026.0.0, PostgreSQL (une base par service), RabbitMQ, Mailpit. La Gateway crée les routes depuis Eureka (discovery locator). Le schéma de chaque base est géré par <b>Flyway</b> et validé par Hibernate. Le module common partage la sécurité et les messages.")
story.append(PageBreak())
h("3. Diagramme de classes")
d = Drawing(460, 510)
box(d, 0, 505, 130, "ShelterCage", ["id, code, zone", "capacity : int", "quarantine : boolean"])
box(d, 270, 505, 150, "Animal", ["id, name, species, breed", "ageMonths, sex", "tags de tempérament", "activityLevel", "status : AnimalStatus"])
box(d, 0, 380, 150, "MedicalRecord", ["id, microchipNumber", "sterilized", "allergies, treatments"])
box(d, 270, 380, 150, "VaccineSchedule", ["id, vaccineName", "intervalDays", "lastDoseOn, nextDueOn"])
box(d, 0, 260, 150, "AdoptionApplication", ["id, animalId", "username, email", "profil du foyer", "status, certificateNumber"])
box(d, 270, 260, 150, "FosterPlacement", ["id, animalId", "startDate, endDate"])
box(d, 270, 150, 150, "FosterFamily", ["id, username, email", "capacity, preferredSpecies", "profil du foyer"])
box(d, 0, 140, 150, "Notification", ["id, eventId, type", "recipient, subject", "emailSent"])
box(d, 0, 50, 130, "AppUser", ["id, username, email"])
box(d, 270, 50, 150, "Role", ["id, name"])
link(d, 130, 480, 270, 480, "0..1     héberge     0..*")
link(d, 270, 440, 150, 370, "1 .. 1")
link(d, 345, 416, 345, 380, "1 .. 0..*")
link(d, 345, 212, 345, 150, "0..*  ..  1")
link(d, 130, 35, 270, 35, "0..*   a les rôles   1..*")
story.append(d)
p("AdoptionApplication.animalId et FosterPlacement.animalId référencent Animal par identifiant (autre microservice). AppUser est lié aux demandes et familles par le nom d'utilisateur du JWT.")
h2("Pattern DTO")
p("animal-service sépare la présentation du métier avec AnimalRequest / AnimalResponse, MedicalRequest / MedicalResponse, etc. L'e-mail du gardien n'est jamais exposé.")
story.append(PageBreak())
h("4. Règles métier")
bl("Capacité des cages contrôlée avec verrou en base ; les animaux en quarantaine sont isolés.",
   "Parcours : SUBMITTED, UNDER_REVIEW, HOME_CHECK, APPROVED, COMPLETED. Le rejet est possible à partir de UNDER_REVIEW.",
   "À la clôture : certificat (texte), animal ADOPTED, cage libérée, autres demandes rejetées, accueil terminé.",
   "Tâche @Scheduled quotidienne : rappels de vaccin à 7 jours ou en retard, envoyés à la famille ou au personnel.",
   "Matching : critères éliminatoires (enfants, autres animaux, expérience, jardin), puis score selon l'activité.")
h("5. Communication synchrone (OpenFeign)")
p("adoption-service appelle animal-service : vérification d'existence et de disponibilité avant une demande ou un placement, liste des animaux pour le matching, nom de l'animal sur le certificat et mise à jour de son statut.")
p("<b>Justification :</b> la décision dépend d'une réponse immédiate. <b>Implémentation :</b> spring-cloud-starter-openfeign, @FeignClient(name=\"animal-service\"), résolution par Eureka et LoadBalancer, JWT transmis dans l'en-tête Authorization. Les erreurs deviennent 404, 409 ou 503.")
p("<b>Limite :</b> la mise à jour entre deux bases n'est pas atomique. L'appel distant est fait en dernier ; un pattern Saga renforcerait la cohérence.")
h("6. Communication asynchrone (RabbitMQ)")
p("<b>Justification :</b> l'envoi d'e-mails ne doit pas ralentir les opérations. <b>Dépendances :</b> spring-boot-starter-rabbitmq et spring-boot-starter-mail.")
table([["Élément", "Valeur"], ["Producteurs", "animal-service (vaccins), adoption-service (demandes)"],
    ["Consommateur", "notification-service (@RabbitListener)"], ["Exchange topic / clé", "safepaws.exchange / notification"],
    ["File / DLQ", "notification.queue / notification.dlq"], ["Format", "JSON, record NotificationEvent"]], [130, 320])
p("Publication après commit, consommateur idempotent (eventId unique), nouvelles tentatives puis Dead Letter Queue. Chaque message est enregistré et envoyé par e-mail. Sans pattern Outbox, un message peut être perdu si RabbitMQ est indisponible juste après le commit.")
h("7. Sécurité")
p("<b>Dépendance :</b> spring-boot-starter-security-oauth2-resource-server. <b>Entités :</b> app_user, role, app_user_roles ; mots de passe BCrypt.")
bl("<b>Sign up</b> : POST /api/auth/signup, rôle USER imposé par le serveur.",
   "<b>Sign in</b> : POST /api/auth/signin, vérification par AuthenticationManager puis JWT HS256 (sub, email, roles, exp 1 h).",
   "<b>Protection</b> : la Gateway puis chaque service vérifient le jeton ; @PreAuthorize réserve la gestion au rôle ADMIN (personnel).",
   "Un utilisateur ne voit que ses demandes et son certificat. La clé de développement se remplace par JWT_SECRET.")
h("8. Démonstration et perspectives")
p("Scénario (requests.http) : admission, vaccin et rappel, matching, accueil puis retour, adoption en quatre étapes, certificat et e-mails sur Mailpit. Perspectives : envoi de photos, certificat PDF, interface web, pattern Outbox.")

SimpleDocTemplate("docs/Rapport_SafePaws.pdf", pagesize=A4, title="Rapport SafePaws").build(story)
