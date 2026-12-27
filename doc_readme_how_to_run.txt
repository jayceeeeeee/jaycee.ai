1. Aller dans le dossier ElasticSearch (sur ton ordinateur)
Lancer une invite de commande dans le dossier
Lancer la commande "bin/ElasticSearch"
Attendre que tout s'initialise

2. Ouvrir Eclipse et ce projet "Jaycee_01"
Aller dans le fichier "Webapp.java"
Lancer l'execution du fichier

3. Lorsqu'un problème de port déjà utilisé survient
Ouvrir une invite de commande quelconque
Puis entrer la commande: 
netstat -ano | findstr :8080
ce qui va donner l'id d'un pid en cours d'execution sur le port 8080
puis tuer la tâche avec cette commande:
taskkill /F /PID 27872
27872 étant l'id de la tâche et peut être n'importe quel id

4. Ouvrir dans le navigateur l'interface de Jaycee sur l'adresse suivante:
localhost:8080/

5. Utiliser Jaycee.