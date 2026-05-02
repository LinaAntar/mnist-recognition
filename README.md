# 🔢 Reconnaissance de Chiffres Manuscrits — MNIST

[![Java](https://img.shields.io/badge/Java-1.8-orange?style=for-the-badge&logo=java)](https://www.java.com)
[![Weka](https://img.shields.io/badge/Weka-3.8.6-blue?style=for-the-badge)](https://www.cs.waikato.ac.nz/ml/weka/)
[![Apache POI](https://img.shields.io/badge/Apache_POI-5.2.3-red?style=for-the-badge)](https://poi.apache.org/)
[![JUnit](https://img.shields.io/badge/Tests-5_passing-brightgreen?style=for-the-badge&logo=junit5)](https://junit.org/junit5/)
[![Accuracy](https://img.shields.io/badge/Précision-98.05%25-brightgreen?style=for-the-badge)](https://github.com/LinaAntar/mnist-recognition)
[![Maven](https://img.shields.io/badge/Maven-build-blueviolet?style=for-the-badge&logo=apachemaven)](https://maven.apache.org/)

> Système complet de reconnaissance de chiffres manuscrits (3 et 5) basé sur MNIST.  
> Projet POO Java — ENSTAB 1TA1 — Année 2025/2026  
> Enseignant : Mohamed Mahmoud Moussa

---

## 📋 Table des Matières

- [Démonstration](#-démonstration)
- [Aperçu](#-aperçu)
- [Description](#-description)
- [Architecture](#-architecture-du-projet)
- [Concepts POO](#-concepts-poo-couverts)
- [Résultats ML](#-résultats-machine-learning)
- [Fonctionnalités Avancées](#-fonctionnalités-avancées)
- [Technologies](#-technologies-utilisées)
- [Installation](#-installation-et-lancement)
- [Tests Unitaires](#-tests-unitaires)
- [Points Techniques](#-points-techniques-remarquables)
- [Auteurs](#-auteurs)

---

## 🎬 Démonstration

![Demo en temps réel](docs/demo.gif)

*Prédiction en temps réel avec score de confiance et matrice de confusion — Random Forest 98,05%*

---

## 📸 Aperçu

| Démarrage | Prédiction 3 — Confiance 100% | Prédiction 5 — Confiance 69% |
|:---------:|:-----------------------------:|:----------------------------:|
| ![](docs/screenshot_gui_empty.png) | ![](docs/screenshot_predict3.png) | ![](docs/screenshot_predict5.png) |

| Incertitude 50/50 | Naive Bayes (86,70%) | Console — 5 parties |
|:-----------------:|:--------------------:|:-------------------:|
| ![](docs/screenshot_uncertainty.png) | ![](docs/screenshot_naivebayes.png) | ![](docs/screenshot_console.png) |

---

## 📝 Description

**MNIST Recognizer** est un système complet de reconnaissance de chiffres manuscrits qui classifie les chiffres **3** et **5** issus de la base de données MNIST. Il couvre l'intégralité des concepts du module de Programmation Orientée Objet Java :

- Architecture orientée objet rigoureuse avec classes abstraites, interfaces et polymorphisme
- Traitement de fichiers multi-format (binaire MNIST, CSV, Excel .xlsx, PNG)
- Machine Learning avec Weka — Random Forest (98,05%) et Naive Bayes (86,70%)
- Interface graphique Swing professionnelle avec prédiction en temps réel
- 5 exceptions personnalisées, copie défensive, tests JUnit 5

---

## 🏗️ Architecture du Projet

```
mnist-recognition/
├── src/main/java/
│   ├── data/
│   │   ├── DataSource.java             ← Classe abstraite (parent)
│   │   ├── BinaryDataSource.java       ← Lecture fichiers MNIST binaires
│   │   ├── TextDataSource.java         ← Lecture/écriture CSV
│   │   └── ExcelDataSource.java        ← Export Excel avec Apache POI
│   ├── exception/
│   │   ├── InvalidMNISTFormatException.java
│   │   ├── DimensionMismatchException.java
│   │   ├── ModelNotTrainedException.java
│   │   ├── MnistIOException.java
│   │   └── DataFormatException.java
│   ├── gui/
│   │   ├── DashboardFrame.java         ← Fenêtre principale
│   │   ├── DrawingPanel.java           ← Zone de dessin 28×28
│   │   └── PredictionButton.java       ← Bouton de prédiction
│   ├── main/
│   │   └── Main.java                   ← Point d'entrée
│   ├── ml/
│   │   ├── Classifier.java             ← Interface ML
│   │   ├── ArffBuilder.java            ← Génération fichier ARFF
│   │   ├── NaiveBayesModel.java        ← Classifieur Naive Bayes
│   │   └── RandomForestModel.java      ← Classifieur Random Forest
│   ├── model/
│   │   ├── MnistImage.java             ← Image 28×28 + label
│   │   ├── PixelVector.java            ← Vecteur de pixels (Comparable)
│   │   └── ModelConfig.java            ← Configuration des modèles
│   └── util/
│       ├── ImageConverter.java         ← Conversion PNG ↔ CSV
│       └── MnistDatasetBuilder.java    ← Construction des datasets
├── src/test/java/
│   └── test/
│       └── MnistModelTest.java         ← 5 tests JUnit 5
├── src/main/resources/mnist/           ← Fichiers binaires MNIST
├── docs/                               ← Screenshots & GIF
└── pom.xml
```

![Structure du projet](docs/screenshot_project.png)

---

## 🧩 Concepts POO Couverts

| Concept POO | Composant du Projet |
|-------------|---------------------|
| **Classes & Encapsulation** | `MnistImage`, `PixelVector`, `ModelConfig` — copie défensive, Javadoc complet |
| **Classe abstraite & Héritage** | `DataSource` → `TextDataSource`, `BinaryDataSource`, `ExcelDataSource` |
| **Interface & Polymorphisme** | `Classifier` → `NaiveBayesModel`, `RandomForestModel` — même variable, même appel |
| **Exceptions personnalisées** | 5 exceptions vérifiées, 2 constructeurs chacune, `@throws` Javadoc |
| **Collections & Génériques** | `List<MnistImage>`, `Map<Integer, List<PixelVector>>`, `TreeMap`, `Collections.sort()` |
| **Interface graphique Swing** | `DrawingPanel`, `DashboardFrame`, `PredictionButton` |
| **API tierces** | Weka (ML), Apache POI (Excel streaming) |

---

## 🤖 Résultats Machine Learning

| Modèle | Précision (CV 10-fold) | Trois corrects | Cinq corrects | Erreurs totales |
|--------|:----------------------:|:--------------:|:-------------:|:---------------:|
| **Random Forest** (100 arbres) | **98,05%** | 977 / 1000 | 984 / 1000 | **39 / 2000** |
| Naive Bayes | 86,70% | 942 / 1000 | 792 / 1000 | 266 / 2000 |

> Validation croisée 10-fold sur 2000 images (1000 "trois" + 1000 "cinq" issus de MNIST)

### Flux d'exécution

```
Fichiers binaires MNIST (60 000 images)
            ↓
BinaryDataSource.readData()           ← Lecture unique (pas de double lecture)
            ↓
MnistDatasetBuilder.createDataset()   ← 1000 "trois" + 1000 "cinq"
            ↓
TextDataSource.writeData()            ← Export CSV
ExcelDataSource.writeData()           ← Export Excel (SXSSFWorkbook streaming)
            ↓
ArffBuilder.buildArff()               ← Génération fichier ARFF pour Weka
            ↓
RandomForestModel.train()             ← CV 10-fold → 98,05%
NaiveBayesModel.train()               ← CV 10-fold → 86,70%
            ↓
DashboardFrame (Swing)                ← Prédiction temps réel + confiance + matrice
```

---

## ✨ Fonctionnalités Avancées

### 🎯 Prédiction en Temps Réel
Un `javax.swing.Timer` déclenche une prédiction toutes les **300ms** pendant le dessin — pas besoin de cliquer sur "Prédire".

### 📊 Score de Confiance
Basé sur `distributionForInstance()` de Weka — affiche `p(trois)` et `p(cinq)` sous forme de barres de progression animées avec pourcentage exact.

### 🔢 Matrice de Confusion
Affichée dans le tableau de bord, issue de la validation croisée. Se met à jour automatiquement lors du changement de modèle dans le dropdown.

### 💾 Sauvegarde PNG
Le dessin courant est exporté via `ImageConverter.textToImage()` avec un nom horodaté (`digit_<timestamp>.png`).

### 🖌️ Pinceau Gaussien Lissé
Noyau gaussien 5×5 avec interpolation entre les points — les traits ressemblent aux vrais chiffres MNIST ce qui améliore la précision des prédictions.

---

## 🛠️ Technologies Utilisées

| Technologie | Version | Usage |
|-------------|:-------:|-------|
| Java | 1.8 | Langage principal |
| Weka | 3.8.6 | Machine Learning (Random Forest, Naive Bayes) |
| Apache POI | 5.2.3 | Export Excel en mode streaming |
| JUnit Jupiter | 5.10.0 | Tests unitaires |
| Maven | — | Gestion des dépendances |
| Swing | — | Interface graphique |

---

## ⚙️ Installation et Lancement

### Prérequis
- Java 8 ou supérieur
- Eclipse IDE avec Maven
- Git
- Fichiers MNIST (`train-images.idx3-ubyte`, `train-labels.idx1-ubyte`)

### Étape 1 — Cloner le dépôt
```bash
git clone https://github.com/LinaAntar/mnist-recognition.git
cd mnist-recognition
```

### Étape 2 — Télécharger les données MNIST
Téléchargez les fichiers depuis [Kaggle MNIST Dataset](https://www.kaggle.com/datasets/hojjatk/mnist-dataset) et placez-les dans :
```
src/main/resources/mnist/
```

### Étape 3 — Mettre à jour les chemins dans `Main.java`
```java
private static final String TRAIN_IMAGES = "chemin/vers/train-images.idx3-ubyte";
private static final String TRAIN_LABELS = "chemin/vers/train-labels.idx1-ubyte";
```

### Étape 4 — Lancer dans Eclipse
```
Clic droit sur Main.java → Run As → Java Application
```

Ou avec Maven :
```bash
mvn clean compile exec:java -Dexec.mainClass="main.Main"
```

---

## 🧪 Tests Unitaires

```bash
mvn test
```

**5 tests JUnit 5 — tous verts ✅**

| Test | Classe | Ce qui est vérifié |
|------|--------|-------------------|
| `testMnistImageRejectsWrongSize` | `MnistImage` | Rejet tableau ≠ 784 pixels |
| `testMnistImageRejectsNull` | `MnistImage` | Rejet tableau null |
| `testMnistImageDefensiveCopy` | `MnistImage` | Immutabilité par copie défensive |
| `testPixelVectorCompareToOrdersByLabel` | `PixelVector` | Tri correct : label 3 < label 5 |
| `testPixelVectorNormalize` | `PixelVector` | 255 → 1.0 et 0 → 0.0 (précision 0.001) |

---

## 💡 Points Techniques Remarquables

- **Zéro double lecture** — `MnistDatasetBuilder(List<MnistImage>)` réutilise la liste déjà chargée, évitant de relire les 60 000 images binaires (gain de 3-4 secondes)
- **Excel en mode streaming** — `SXSSFWorkbook(100)` garde seulement 100 lignes en mémoire, évite le `OutOfMemoryError` sur 2000 lignes
- **Copie défensive** — `pixels.clone()` dans `MnistImage` et `PixelVector` garantit l'immutabilité des données
- **Inversion MNIST** — `255 - gray` appliqué dans `DrawingPanel.getPixelVector()` pour respecter la convention MNIST (fond=0, encre=255)
- **ModelConfig** — encapsule folds, seed et numTrees, passé au constructeur des modèles pour une configuration centralisée

---

## 👩‍💻 Auteurs

**Lina Antar**  
Étudiante — Ingénierie en Technologies Avancées  
ENSTAB — Borj-Cédria

**Rawen Baccar**  
Étudiante — Ingénierie en Technologies Avancées  
ENSTAB — Borj-Cédria

---

## 📄 Licence

Projet académique — ENSTAB 2025/2026. Tous droits réservés.

---

*Construit avec Java, Weka et Apache POI*
