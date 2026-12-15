#!/usr/bin/env python3
"""Recette de bout en bout : rejoue un parcours complet par HTTP sur l'application demarree.

Usage : python3 recette/recette.py [adresse]     (defaut : http://localhost:8080/EcoleInterface)
Les donnees creees portent le prefixe RC_ et sont supprimees a la fin.
"""
import http.cookiejar
import re
import sys
import time
import urllib.error
import urllib.parse
import urllib.request

BASE = (sys.argv[1] if len(sys.argv) > 1 else "http://localhost:8080/EcoleInterface").rstrip("/")
resultats = []


class SansRedirection(urllib.request.HTTPRedirectHandler):
    def redirect_request(self, *args):
        return None


class Navigateur:
    def __init__(self):
        self.cookies = http.cookiejar.CookieJar()
        self.suit = urllib.request.build_opener(urllib.request.HTTPCookieProcessor(self.cookies))
        self.brut = urllib.request.build_opener(urllib.request.HTTPCookieProcessor(self.cookies), SansRedirection())
        self.jeton = ""

    def appel(self, chemin, donnees=None, suivre=True):
        corps = None if donnees is None else urllib.parse.urlencode(donnees).encode()
        try:
            r = (self.suit if suivre else self.brut).open(BASE + chemin, corps, timeout=20)
        except urllib.error.HTTPError as e:
            r = e
        texte = r.read().decode("utf-8")
        trouve = re.search(r'name="csrf" value="([^"]+)"', texte)
        if trouve:
            self.jeton = trouve.group(1)
        return r.status, texte, r.headers

    def connexion(self, login, mdp, **plus):
        self.appel("/Connexion")
        return self.appel("/Connexion", {"login": login, "motdepasse": mdp, "csrf": self.jeton, **plus})

    def lire(self, action, **p):
        return self.appel("/ControleurPrincipal?" + urllib.parse.urlencode({"idaction": action, **p}))

    def envoyer(self, action, suivre=True, **p):
        return self.appel("/ControleurPrincipal", {"idaction": action, "csrf": self.jeton, **p}, suivre)


def verifier(nom, condition):
    resultats.append(bool(condition))
    print(("OK    " if condition else "ECHEC ") + nom)


def contient(nom, reponse, *textes, statut=200):
    page = reponse[1].replace("&#039;", "'").replace("&#034;", '"')
    manque = [t for t in textes if t not in page]
    verifier(nom + (f"  [statut {reponse[0]}, absent : {manque}]" if manque or reponse[0] != statut else ""),
             not manque and reponse[0] == statut)


a = Navigateur()
# ---- acces et connexion
contient("Sans connexion, toute page mene au formulaire", a.lire("alleleves"), "Se connecter")
contient("Les vues ne sont pas accessibles directement", a.appel("/WEB-INF/vues/eleves.jsp"), statut=404)
contient("Mauvais mot de passe refuse", a.connexion("admin", "faux"), "Identifiant ou mot de passe incorrect")
avant = {c.name: c.value for c in a.cookies}.get("JSESSIONID")
a.appel("/ControleurPrincipal?idaction=alllivres")
contient("Connexion, puis retour a la page demandee", a.connexion("admin", "Admin2026!", retenir="on"), "<h1>Livres</h1>")
cookies = {c.name: c for c in a.cookies}
verifier("Nouvel identifiant de session apres connexion", cookies["JSESSIONID"].value != avant)
verifier("Cookie d'identifiant present et date", cookies["ecole_identifiant"].value == "admin" and cookies["ecole_identifiant"].expires)
verifier("Cookies HttpOnly", all(c.has_nonstandard_attr("HttpOnly") for c in a.cookies))
contient("Accueil", a.appel("/index.jsp"), "Gestion de l'école")

# ---- eleves
for n in ("RC_A", "RC_B", "RC_C", "RC_Z"):
    a.envoyer("deleteelevebynum", numelev=n, confirmer="oui")
for n in ("9801", "9802", "9803"):
    a.envoyer("deletechambrebyno", no=n, confirmer="oui")
a.envoyer("deleteuvbycode", code="RC_UV", confirmer="oui")
a.envoyer("rendrelivre", cote="RC_L")
a.envoyer("deletelivrebycote", cote="RC_L", confirmer="oui")
a.appel("/index.jsp")

s, _, h = a.envoyer("addeleve", suivre=False, numelev="RC_A", nomelev="Zoé <b>Recette</b>", agelev="20", adresselev="1 rue d'Été")
verifier("Ajout d'un eleve : redirection (pas de double envoi)", s == 302 and "getelevebynum" in h["Location"])
contient("Fiche de l'eleve, accents corrects et HTML neutralise", a.lire("getelevebynum", numelev="RC_A"), "a été ajouté", "Zoé &lt;b&gt;Recette", "rue d'Été")
contient("Le message n'apparait qu'une fois", a.lire("getelevebynum", numelev="RC_A"), "Zoé")
verifier("  (verification)", "a été ajouté" not in a.lire("getelevebynum", numelev="RC_A")[1])
contient("Doublon refuse, saisie conservee", a.envoyer("addeleve", numelev="RC_A", nomelev="Autre nom", agelev="33"), "déjà utilisé", 'value="Autre nom"', 'value="33"')
contient("Age invalide refuse", a.envoyer("addeleve", numelev="RC_Z", nomelev="X", agelev="-3"), "L'âge doit être")
for n, nom in (("RC_B", "Bob Recette"), ("RC_C", "Carl Recette")):
    a.envoyer("addeleve", numelev=n, nomelev=nom, agelev="21")
contient("Formulaire de modification pre-rempli", a.lire("editeleve", numelev="RC_B"), 'value="Bob Recette"', 'value="21"')
contient("Recherche par nom", a.lire("alleleves", q="recette"), "3 résultats")
p = a.lire("alleleves", q="recette", tri="nom", ordre="desc")[1]
verifier("Tri decroissant", p.index("Zoé") < p.index("Carl") < p.index("Bob"))
contient("Injection SQL dans la recherche et le tri sans effet", a.lire("alleleves", q="' OR 1=1 -- ", tri="1;DROP"), "Aucun élève")

# ---- chambres
contient("Ajout d'une chambre de 2 places", a.envoyer("addchambre", no="9801", prix="310,50", capacite="2"), "a été ajoutée", "0 / 2")
a.envoyer("addchambre", no="9802", prix="200", capacite="1")
contient("Doublon de chambre refuse", a.envoyer("addchambre", no="9801", prix="1", capacite="1"), "existe déjà")
contient("Loger un eleve", a.envoyer("affecterchambre", no="9801", num="RC_A"), "est logé", "1 / 2")
contient("Double affectation refusee", a.envoyer("affecterchambre", no="9802", num="RC_A"), "a déjà une chambre")
a.envoyer("affecterchambre", no="9801", num="RC_B")
contient("Chambre complete", a.envoyer("affecterchambre", no="9801", num="RC_C"), "est complète")
contient("Capacite non reductible sous l'occupation", a.envoyer("updatechambre", ancien="9801", no="9801", prix="300", capacite="1"), "inférieure au nombre d'occupants")
contient("Changer de chambre", a.envoyer("affecterchambre", no="9802", num="RC_B", changement="oui"), "est logé", "1 / 1")
contient("Liberer une place", a.envoyer("libererchambre", no="9802", num="RC_B"), "a quitté sa chambre", "0 / 1")

# ---- livres
contient("Ajout d'un livre", a.envoyer("addlivre", cote="RC_L", titre="Livre recette"), "a été ajouté", "Disponible")
contient("Modification du titre", a.envoyer("updatelivre", ancien="RC_L", cote="RC_L", titre="Livre modifié"), "Livre modifié", "a été modifié")
contient("Emprunt", a.envoyer("emprunterlivre", cote="RC_L", num="RC_A"), "est prêté", "En cours", "depuis le " + time.strftime("%d/%m/%Y"))
contient("Deuxieme emprunt simultane refuse", a.envoyer("emprunterlivre", cote="RC_L", num="RC_B"), "déjà emprunté")
contient("Suppression d'un livre emprunte refusee", a.envoyer("deletelivrebycote", cote="RC_L", confirmer="oui"), "enregistrez d'abord son retour")
contient("Filtre des livres empruntes", a.lire("alllivres", etat="emprunte", q="RC_L"), "Livre modifié", "1 résultat")

# ---- uv et inscriptions
contient("Ajout d'une UV de 1 place", a.envoyer("adduv", code="RC_UV", intitule="UV recette", nbh="20", credits="3", capacite="1", coord="Mme Test"), "a été ajoutée", "0 / 1")
contient("Heures invalides refusees", a.envoyer("adduv", code="RC_X", intitule="x", nbh="128", credits="1", capacite="1"), "nombre d'heures")
contient("Inscription avec note", a.envoyer("addinscrit", code="RC_UV", num="RC_A", note="15,5"), "est inscrit", "15.5")
contient("Inscription en double refusee", a.envoyer("addinscrit", code="RC_UV", num="RC_A"), "déjà inscrit")
contient("UV complete", a.envoyer("addinscrit", code="RC_UV", num="RC_B"), "est complète")
contient("Note hors bornes refusee", a.envoyer("updatenote", code="RC_UV", num="RC_A", note="25"), "entre 0 et 20")
contient("Note modifiee", a.envoyer("updatenote", code="RC_UV", num="RC_A", note="18"), "18.0/20")
contient("Inscriptions d'un eleve", a.lire("inscritsbyeleve", num="RC_A"), "UV recette")

# ---- cascade
contient("Renommer un eleve met a jour ses liens", a.envoyer("updateeleve", ancien="RC_A", numelev="RC_Z", nomelev="Zoé Recette", agelev="20"), "chambre 9801", "Livre modifié", "UV recette")
contient("La suppression annonce ses consequences", a.envoyer("deleteelevebynum", numelev="RC_Z"), "Confirmer la suppression", "chambre 9801", "1 livre(s)", "1 inscription(s)")
contient("Rien n'est supprime avant confirmation", a.lire("getelevebynum", numelev="RC_Z"), "Zoé Recette")
contient("Suppression confirmee", a.envoyer("deleteelevebynum", numelev="RC_Z", confirmer="oui"), "a été supprimé")
contient("Le livre est redevenu disponible", a.lire("getlivrebycote", cote="RC_L"), "Disponible")
contient("La place et l'inscription sont liberees", a.lire("getuvbycode", code="RC_UV"), "0 / 1")
contient("La chambre est vide", a.lire("getchambrebyno", no="9801"), "0 / 2")

# ---- administration et droits
contient("Tableau de bord", a.lire("tableaubord"), "Internat", "Remplissage des UV")
contient("Comptes", a.lire("comptes"), "Votre compte")
a.envoyer("deletecompte", login="rc_compte", confirmer="oui")
contient("Creation d'un compte", a.envoyer("addcompte", login="rc_compte", motdepasse="Recette2026", role="USER"), "a été créé")
contient("Son propre compte est protege", a.envoyer("deletecompte", login="admin", confirmer="oui"), "votre propre compte")
u = Navigateur()
contient("Connexion du nouveau compte", u.connexion("rc_compte", "Recette2026"), "consultation")
contient("Consultation autorisee", u.lire("alleleves"), "Élèves")
verifier("Aucun bouton de modification", "Ajouter un élève" not in u.lire("alleleves")[1])
contient("Administration interdite", u.lire("tableaubord"), "réservée aux administrateurs", statut=403)
contient("Modification interdite, meme en forgeant la requete", u.envoyer("deleteelevebynum", numelev="RC_B", confirmer="oui"), "réservée", statut=403)
contient("Deconnexion", u.appel("/Deconnexion", {"csrf": u.jeton}), "Se connecter")
contient("Session fermee", u.lire("alleleves"), "Se connecter")

# ---- protocole et erreurs
bon = a.jeton
a.jeton = "faux"
contient("Jeton CSRF faux refuse", a.envoyer("deleteuvbycode", code="RC_UV", confirmer="oui"), "expiré", statut=403)
a.jeton = bon
contient("Modification par lien (GET) refusee", a.lire("deleteuvbycode", code="RC_UV", confirmer="oui"), "par un formulaire", statut=405)
contient("Action inconnue, script neutralise", a.lire("<script>x</script>"), "&lt;script&gt;", statut=404)
contient("Page inexistante", a.appel("/nimporte"), "Page introuvable", statut=404)
contient("Theme sombre memorise par cookie", a.appel("/Theme", {"theme": "sombre", "csrf": a.jeton}), 'class="sombre"')
_, _, h = a.appel("/index.jsp")
verifier("En-tetes de securite", h["X-Frame-Options"] == "DENY" and "default-src 'self'" in h["Content-Security-Policy"])

# ---- nettoyage
for action, p in (("deleteelevebynum", {"numelev": "RC_B"}), ("deleteelevebynum", {"numelev": "RC_C"}), ("deletechambrebyno", {"no": "9801"}),
                  ("deletechambrebyno", {"no": "9802"}), ("deletelivrebycote", {"cote": "RC_L"}), ("deleteuvbycode", {"code": "RC_UV"}), ("deletecompte", {"login": "rc_compte"})):
    contient("Nettoyage " + action, a.envoyer(action, confirmer="oui", **p), "supprimé")

print(f"\n{sum(resultats)}/{len(resultats)} verifications reussies")
sys.exit(0 if all(resultats) else 1)
