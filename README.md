# 🔢 Reconnaissance de Chiffres Manuscrits — MNIST

> Projet de mini-projet POO Java — ENSTAB 1TA1 — Année 2025/2026  
> Enseignant : Mohamed Mahmoud Moussa

---

## 🎬 Démonstration

![Demo en temps réel](docs/demo.gif)

*Prédiction en temps réel avec score de confiance et matrice de confusion*

---

## 📸 Aperçu

| Démarrage | Prédiction 3 (100%) | Prédiction 5 (69%) |
|:---------:|:-------------------:|:------------------:|
| ![](docs/screenshot_gui_empty.png) | ![](docs/screenshot_predict3.png) | ![](docs/screenshot_predict5.png) |

| Incertitude 50/50 | Naive Bayes | Console |
|:-----------------:|:-----------:|:-------:|
| ![](docs/screenshot_uncertainty.png) | ![](docs/screenshot_naivebayes.png) | ![](docs/screenshot_console.png) |

---

## 📋 Description

Ce projet implémente un système complet de **reconnaissance de chiffres manuscrits** (3 et 5) basé sur la base de données MNIST. Il couvre l'intégralité des concepts du module de Programmation Orientée Objet Java :

- **Classes abstraites & Héritage** — hiérarchie `DataSource`
- **Interfaces & Polymorphisme** — interface `Classifier`
- **Exceptions personnalisées** — 5 exceptions vérifiées
- **Collections & Génériques** — `List<MnistImage>`, `Map<Integer, List<PixelVector>>`
- **Traitement de fichiers** — binaire MNIST, CSV, Excel (.xlsx), PNG
- **Machine Learning** — Weka (Random Forest + Naive Bayes)
- **Interface graphique** — Swing avec prédiction en temps réel

---

## 🏗️ Architecture du Projet

```
mnist-recognition/
├── src/main/java/
│   ├── data/
│   │   ├── DataSource.java          ← Classe abstraite (parent)
│   │   ├── BinaryDataSource.java    ← Lecture fichiers MNIST binaires
│   │   ├── TextDataSource.java      ← Lecture/écriture CSV
│   │   └── ExcelDataSource.java     ← Export Excel avec Apache POI
│   ├── exception/
│   │   ├── InvalidMNISTFormatException.java
│   │   ├── DimensionMismatchException.java
│   │   ├── ModelNotTrainedException.java
│   │   ├── MnistIOException.java
│   │   └── DataFormatException.java
│   ├── gui/
│   │   ├── DashboardFrame.java      ← Fenêtre principale
│   │   ├── DrawingPanel.java        ← Zone de dessin 28×28
│   │   └── PredictionButton.java    ← Bouton de prédiction
│   ├── main/
│   │   └── Main.java                ← Point d'entrée
│   ├── ml/
│   │   ├── Classifier.java          ← Interface ML
│   │   ├── ArffBuilder.java         ← Génération fichier ARFF
│   │   ├── NaiveBayesModel.java     ← Classifieur Naive Bayes
│   │   └── RandomForestModel.java   ← Classifieur Random Forest
│   ├── model/
│   │   ├── MnistImage.java          ← Image 28×28 + label
│   │   ├── PixelVector.java         ← Vecteur de pixels (Comparable)
│   │   └── ModelConfig.java         ← Configuration des modèles
│   └── util/
│       ├── ImageConverter.java      ← Conversion PNG ↔ CSV
│       └── MnistDatasetBuilder.java ← Construction des datasets
├── src/test/java/
│   └── test/
│       └── MnistModelTest.java      ← 5 tests JUnit 5
├── src/main/resources/mnist/        ← Fichiers binaires MNIST
├── docs/                            ← Screenshots & GIF
└── pom.xml
```

---

## 🤖 Résultats Machine Learning

| Modèle | Précision (CV 10-fold) | Trois corrects | Cinq corrects |
|--------|:----------------------:|:--------------:|:-------------:|
| **Random Forest** (100 arbres) | **98,05%** | 977 / 1000 | 984 / 1000 |
| Naive Bayes | 86,70% | 942 / 1000 | 792 / 1000 |

> Validation croisée 10-fold sur 2000 images (1000 "trois" + 1000 "cinq")

---

## ✨ Fonctionnalités Avancées

### 🎯 Prédiction en temps réel
Un `javax.swing.Timer` déclenche une prédiction toutes les **300ms** pendant le dessin — pas besoin de cliquer sur "Prédire".

### 📊 Score de confiance
Basé sur `distributionForInstance()` de Weka — affiche `p(trois)` et `p(cinq)` sous forme de barres de progression animées.

### 🔢 Matrice de confusion
Affichée directement dans le tableau de bord, issue de la validation croisée. Se met à jour automatiquement lors du changement de modèle.

### 💾 Sauvegarde PNG
Le dessin courant est exporté via `ImageConverter.textToImage()` avec un nom horodaté (`digit_<timestamp>.png`).

### 🖌️ Pinceau gaussien lissé
Noyau gaussien 5×5 avec interpolation entre les points de la souris — les traits ressemblent aux vrais chiffres MNIST.

---

## 🛠️ Technologies Utilisées

| Technologie | Version | Usage |
|-------------|---------|-------|
| Java | 1.8 | Langage principal |
| Weka | 3.8.6 | Machine Learning |
| Apache POI | 5.2.3 | Export Excel |
| JUnit Jupiter | 5.10.0 | Tests unitaires |
| Maven | — | Gestion des dépendances |

---

## ⚙️ Installation et Lancement

### Prérequis
- Java 8 ou supérieur
- Eclipse IDE avec Maven
- Fichiers MNIST (`train-images.idx3-ubyte`, `train-labels.idx1-ubyte`)

### Étapes

**1. Cloner le dépôt**
```bash
git clone https://github.com/votre-username/mnist-recognition.git
cd mnist-recognition
```

**2. Télécharger les données MNIST**

Téléchargez les fichiers depuis [Kaggle MNIST Dataset](https://www.kaggle.com/datasets/hojjatk/mnist-dataset) et placez-les dans :
```
src/main/resources/mnist/
```

**3. Mettre à jour les chemins dans `Main.java`**
```java
private static final String TRAIN_IMAGES = "chemin/vers/train-images.idx3-ubyte";
private static final String TRAIN_LABELS = "chemin/vers/train-labels.idx1-ubyte";
```

**4. Lancer avec Maven**
```bash
mvn clean compile exec:java -Dexec.mainClass="main.Main"
```

Ou dans Eclipse : clic droit sur `Main.java` → **Run As → Java Application**

---

## 🧪 Tests Unitaires

```bash
mvn test
```

5 tests JUnit 5 — tous verts ✅ :

| Test | Ce qui est vérifié |
|------|-------------------|
| `testMnistImageRejectsWrongSize` | Rejet tableau ≠ 784 pixels |
| `testMnistImageRejectsNull` | Rejet tableau null |
| `testMnistImageDefensiveCopy` | Immutabilité par copie défensive |
| `testPixelVectorCompareToOrdersByLabel` | Tri correct : label 3 < label 5 |
| `testPixelVectorNormalize` | 255 → 1.0 et 0 → 0.0 |

---

## 📁 Structure du Projet (Package Explorer)

![Structure du projet](docs/screenshot_project.png)

---

## 💡 Points Techniques Remarquables

- **Zéro double lecture** — `MnistDatasetBuilder(List<MnistImage>)` réutilise la liste déjà chargée en mémoire, évitant de relire les 60 000 images binaires
- **Excel en mode streaming** — `SXSSFWorkbook(100)` garde seulement 100 lignes en mémoire, évite le `OutOfMemoryError` sur 2000 lignes
- **Copie défensive** — `pixels.clone()` dans `MnistImage` et `PixelVector` garantit l'immutabilité
- **Inversion MNIST** — `255 - gray` appliqué dans `DrawingPanel.getPixelVector()` pour respecter la convention fond=0, encre=255
- **ModelConfig** — encapsule folds, seed et numTrees, passé au constructeur des modèles

---

## 📄 Licence

Projet académique — ENSTAB 2025/2026. Tous droits réservés.
