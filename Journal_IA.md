# Journal IA — Hei Kilasy

Outil utilisé : codex , dans vscode

## Changement : exercices minutés

### Échange 1 — 15:00

Demande : « Ajouter une durée en minutes, un endpoint pour démarrer l'exercice et refuser les soumissions après la fin du temps. Les exercices peuvent avoir une échéance, et le relevé doit indiquer le temps utilisé. »

Proposition : ajouter `duration_minutes` à `exercise`, créer `exercise_start` pour mémoriser le démarrage de chaque étudiant et ajouter `POST /exercises/{id}/start`. Lors d'une soumission, comparer l'heure à `started_at + durationMinutes` et retourner HTTP 422 si la durée est dépassée. Conserver `LatePenalty` lorsque l'exercice possède aussi une échéance et ajouter `timeUsedMinutes` au relevé.

Décision : gardé.

Pourquoi : cette solution permet d'avoir une durée seule, une échéance seule ou les deux. Les exercices sans durée gardent leur fonctionnement précédent, et le démarrage est propre à chaque étudiant.

Vérification : le démarrage renvoie l'heure de début et l'heure d'expiration ; une soumission sans démarrage ou après expiration est refusée avec HTTP 422 ; la pénalité d'échéance est conservée et le relevé expose le temps utilisé.

## Bilan

- Fichiers modifiés : `schema.sql`, `Exercise.java`, `ExerciseController.java`, `SubmissionController.java`, `GradeReport.java`, `LatePenalty.java`
- Fonctionnalités : durée optionnelle, démarrage par étudiant, refus HTTP 422 après expiration, temps utilisé dans le relevé
- Vérification Maven : bloquée par les permissions d'accès à `C:\.m2\repository` dans l'environnement
