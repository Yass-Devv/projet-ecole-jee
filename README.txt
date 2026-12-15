================================================================================
                 PROJET ECOLE - Application web JEE (MVC 2)
                 Rendu du 15 decembre 2026
================================================================================

1. PRESENTATION
--------------------------------------------------------------------------------
Application web de gestion d'une ecole : eleves, chambres, livres de la
bibliotheque, unites de valeur (UV) et inscriptions des eleves aux UV (avec
notes). Toutes les operations (ajout, recherche, liste, modification,
suppression) sont disponibles depuis un navigateur.

Le workspace Eclipse contient deux projets :

  EcoleModel      Projet Java : couche Modele (Beans, DAO, Wrappers, utilitaire
                  de connexion JDBC) + 57 tests JUnit 5 + script SQL.
  EcoleInterface  Projet Web dynamique : couche Metier, Controleur unique
                  (servlet), Vues JSP/JSTL + 86 tests JUnit 5.

Documents joints (racine du workspace) :
  README.txt          ce fichier
  RAPPORT_PROJET.md   rapport academique (criteres DEV9)
  RAPPORT_TESTS.md    rapport detaille des tests


2. ARCHITECTURE MVC 2
--------------------------------------------------------------------------------

  Navigateur
     |  formulaire HTML (parametre idaction)
     v
  ControleurPrincipal  (@WebServlet "/ControleurPrincipal" et "/MainServlet")
     |  table de routage : idaction -> traitement metier
     v
  Metier  (EleveMetier, ChambreMetier, LivreMetier, UvMetier, InscritMetier)
     |  validation des saisies, regles de gestion, messages
     v
  DAO  (EleveDao, ChambreDao, LivreDao, UvDao, InscritDao)  --JDBC-->  MySQL
     |  lecture : Wrapper {objet | liste, codeResponse}
     |  ecriture : int (lignes affectees ou code d'erreur negatif)
     v
  Metier pose des attributs de requete puis retourne le nom de la JSP
     v
  ControleurPrincipal --forward--> JSP (JSTL, aucun scriptlet) --> HTML

Paquetages :
  EcoleModel
    com.s4m.jee.ecole.beans      Eleve, Chambre, Livre, Uv, Inscrit
    com.s4m.jee.ecole.dao        un DAO par table
    com.s4m.jee.ecole.wrappers   10 Wrappers (objet / liste) + CodeResponse
    com.s4m.jee.ecole.utils      DBAction (connexion JDBC)
    com.s4m.jee.ecole.test       (src)  5 tests console historiques (main)
                                 (test) 5 classes JUnit 5 : *DaoTest
  EcoleInterface
    com.s4m.jee.ecole.inter.controleur  ControleurPrincipal
    com.s4m.jee.ecole.inter.metier      5 classes *Metier + Validation
                                        + MetierSupport
    com.s4m.jee.ecole.inter.test        (test) MetierValidationTest,
                                        ControleurRouteTest, RequeteFactice

Codes de retour (classe CodeResponse) :
     1  SUCCES             objet(s) trouve(s)
     0  AUCUN_RESULTAT     rien en base (objet null / liste vide)
    -1  ERREUR_SQL         erreur SQL (valeur hors limites, ...)
    -2  ERREUR_CONNEXION   serveur MySQL injoignable
    -3  DOUBLON            cle primaire deja existante (MySQL 1062)
    -4  CONTRAINTE_FK      cle etrangere violee (MySQL 1451 / 1452)
    -5  ERREUR_TECHNIQUE   exception Java inattendue


3. PREREQUIS TECHNIQUES
--------------------------------------------------------------------------------
  - Java 17 (compilation --release 17 ; l'IDE peut fournir un JDK plus recent)
  - Eclipse IDE for Enterprise Java and Web Developers
  - Apache Tomcat 9 (teste avec 9.0.100, fourni dans le workspace)
  - MySQL 8 sous MAMP (teste avec 8.0.46)
        hote localhost, port 8889, base "ecole", utilisateur root / root
  - Bibliotheques (deja presentes) :
        mysql-connector-java-5.1.7-bin.jar  (racine du workspace et
                                             EcoleInterface/WebContent/WEB-INF/lib)
        jstl-1.2.jar, taglibs-standard-impl-1.2.5.jar  (WEB-INF/lib)
        JUnit 5 (bibliotheque "JUnit 5" integree a Eclipse)


4. SCHEMA RELATIONNEL
--------------------------------------------------------------------------------
  eleve   (num PK, no -> chambre.no, nom, age, adresse)
  chambre (no PK, num -> eleve.num, prix)
  livre   (cote PK, num -> eleve.num, titre, datepret)
  uv      (code PK, nbh, coord)
  inscrit (code -> uv.code, num -> eleve.num, note)   PK (code, num)

  Toutes les cles etrangeres : ON DELETE NO ACTION (suppression d'une ligne
  referencee refusee) / ON UPDATE CASCADE.
  Reference circulaire eleve <-> chambre : l'interface gere l'occupant d'une
  chambre par chambre.num.

        +---------+  no  -> +---------+
        |  eleve  |<------->| chambre |
        +---------+ <- num  +---------+
          ^     ^
     num  |     | num
   +------+     +-------+        code
   | livre |    | inscrit |---------------> +----+
   +-------+    +---------+                 | uv |
                                            +----+

  Le script complet (tables + cles + jeu de donnees) :
        EcoleModel/sql/ecole.sql
  ATTENTION : il supprime puis recree les 5 tables.


5. GUIDE DE DEPLOIEMENT PAS A PAS
--------------------------------------------------------------------------------
  Etape 1 - Base de donnees
    a. Demarrer MAMP (serveurs Apache + MySQL ; MySQL sur le port 8889).
    b. Ouvrir phpMyAdmin (http://localhost:8888/phpMyAdmin) > Importer >
       choisir EcoleModel/sql/ecole.sql > Executer.
       (ou en ligne de commande :
        /Applications/MAMP/Library/bin/mysql80/bin/mysql -uroot -proot
            -h127.0.0.1 -P8889 < EcoleModel/sql/ecole.sql)

  Etape 2 - Import dans Eclipse
    a. File > Open Projects from File System : EcoleModel puis EcoleInterface
       (ou ouvrir directement ce dossier comme workspace).
    b. Selectionner les deux projets > F5 (Refresh) > Project > Clean...
    c. Verifier la vue Problems : 0 erreur.

  Etape 3 - Lier EcoleModel a l'application web (OBLIGATOIRE)
    Clic droit sur EcoleInterface > Properties > Deployment Assembly >
    Add... > Project > EcoleModel > Finish > Apply and Close.
    Sans cette etape, Tomcat ne trouve pas les classes du modele
    (NoClassDefFoundError).

  Etape 4 - Serveur Tomcat
    a. Vue Servers > Tomcat v9.0 Server at localhost (creer le serveur s'il
       n'existe pas : New > Server > Apache > Tomcat v9.0, repertoire
       apache-tomcat-9.0.100 du workspace).
    b. Clic droit > Add and Remove... > ajouter EcoleInterface.
    c. Clic droit > Clean... puis Start.

  Etape 5 - Utilisation
    Ouvrir http://localhost:8080/EcoleInterface/
    La barre de navigation donne acces aux 5 rubriques (Eleves, Chambres,
    Livres, UV, Inscriptions). Chaque rubrique regroupe les formulaires
    d'ajout, de recherche, de modification et de suppression, et un lien vers
    la liste complete.

  Etape 6 - Tests
    a. EcoleModel (MAMP demarre) : clic droit sur le dossier "test" >
       Run As > JUnit Test  -> 57 tests verts.
    b. EcoleInterface (aucune base necessaire) : clic droit sur le dossier
       "test" > Run As > JUnit Test  -> 86 tests verts.
    c. Recette manuelle : voir RAPPORT_TESTS.md, section 4.


6. ACTIONS DU CONTROLEUR (parametre idaction, casse indifferente)
--------------------------------------------------------------------------------
  eleve   : addeleve, getelevebynum, alleleves, updateeleve, deleteEleveBynum
  chambre : addchambre, getchambrebyno, allchambres, updatechambre,
            deletechambrebyno
  livre   : addlivre, getlivrebycote, alllivres, livresdispo, emprunterlivre,
            rendrelivre, deletelivrebycote
  uv      : adduv, getuvbycode, alluvs, updateuv, deleteuvbycode
  inscrit : addinscrit, getinscrit, allinscrits, inscritsbyeleve,
            inscritsbyuv, updatenote, deleteinscrit
  idaction absent ou vide  -> redirection vers /index.jsp
  idaction inconnu         -> /WEB-INF/error.jsp avec message


7. DEPANNAGE
--------------------------------------------------------------------------------
  "codeResponse = -2" / connexion impossible
        MAMP n'est pas demarre ou MySQL n'ecoute pas sur le port 8889.
  NoClassDefFoundError com/s4m/jee/ecole/dao/...
        Etape 3 (Deployment Assembly) non realisee.
  Accents incorrects
        Toutes les JSP sont en UTF-8 ; ne pas les re-enregistrer en ISO-8859-1.
  Port 8080 occupe
        Modifier le port HTTP du serveur Tomcat dans la vue Servers.
================================================================================
