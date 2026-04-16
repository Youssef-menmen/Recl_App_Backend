-- ─────────────────────────────────────────────
-- Données initiales correspondant aux exemples
-- du frontend (INIT_COMPLAINTS dans App.js)
-- ─────────────────────────────────────────────

INSERT INTO complaints (id, platform, category, status, complaint_date, priority, subject, first_name, last_name, student_id, email, description) VALUES
(
  'REC-2024-001',
  'Coursera',
  'Certificat non reçu',
  'En cours',
  '2024-11-28',
  'high',
  'Certificat Python non délivré après validation',
  'Amina',
  'Belkadi',
  'ETU-2024-0042',
  'amina.belkadi@uni.ma',
  'J''ai terminé le cours Python for Everybody il y a 2 semaines mais je n''ai toujours pas reçu mon certificat.'
),
(
  'REC-2024-002',
  'Oracle MyLearn',
  'Accès à la formation',
  'Validé',
  '2024-11-20',
  'medium',
  'Impossible d''accéder au cours Java Advanced',
  'Youssef',
  'Ouali',
  'ETU-2024-0018',
  'y.ouali@uni.ma',
  'Le lien vers le cours Java Advanced me renvoie une erreur 403.'
),
(
  'REC-2024-003',
  'CrossKnowledge',
  'Résultats non enregistrés',
  'En attente',
  '2024-12-01',
  'medium',
  'Score du module Management non sauvegardé',
  'Sara',
  'Amine',
  'ETU-2024-0031',
  's.amine@uni.ma',
  'Après avoir terminé le module Management, mon score n''apparaît pas dans mon tableau de bord.'
),
(
  'REC-2024-004',
  'Coursera',
  'Quiz ou évaluation',
  'En attente',
  '2024-12-03',
  'low',
  'Quiz bloqué à 80%',
  'Karim',
  'Nassir',
  'ETU-2024-0055',
  'k.nassir@uni.ma',
  'Le quiz du module 4 se bloque toujours à 80% et ne valide pas ma réponse finale.'
);
