# Reconnaissance de Chiffres Manuscrits — MNIST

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

## Table des Matières

- [Démonstration](#démonstration)
- [Aperçu](#aperçu)
- [Description](#description)
- [Architecture](#architecture-du-projet)
- [Concepts POO](#concepts-poo-couverts)
- [Résultats ML](#résultats-machine-learning)
- [Fonctionnalités Avancées](#fonctionnalités-avancées)
- [Technologies](#technologies-utilisées)
- [Installation](#installation-et-lancement)
- [Tests Unitaires](#tests-unitaires)
- [Points Techniques](#points-techniques-remarquables)
- [Auteurs](#auteurs)

---

## Démonstration

![Demo en temps réel](docs/demo.gif)

*Prédiction en temps réel avec score de confiance et matrice de confusion — Random Forest 98,05%*

---

## Aperçu

| Démarrage | Prédiction 3 — Confiance 100% | Prédiction 5 — Confiance 69% |
|:---------:|:-----------------------------:|:----------------------------:|
| ![](docs/screenshot_gui_empty.png) | ![](docs/screenshot_predict3.png) | ![](docs/screenshot_predict5.png) |

| Incertitude 50/50 | Naive Bayes (86,70%) | Console — 5 parties |
|:-----------------:|:--------------------:|:-------------------:|
| ![](docs/screenshot_uncertainty.png) | ![](docs/screenshot_naivebayes.png) | ![](docs/screenshot_console.png) |

---

## Description

**MNIST Recognizer** est un système complet de reconnaissance de chiffres manuscrits qui classifie les chiffres **3** et **5** issus de la base de données MNIST. Il couvre l'intégralité des concepts du module de Programmation Orientée Objet Java :

- Architecture orientée objet rigoureuse avec classes abstraites, interfaces et polymorphisme
- Traitement de fichiers multi-format (binaire MNIST, CSV, Excel .xlsx, PNG)
- Machine Learning avec Weka — Random Forest (98,05%) et Naive Bayes (86,70%)
- Interface graphique Swing professionnelle avec prédiction en temps réel
- 5 exceptions personnalisées, copie défensive, tests JUnit 5

---

## Architecture du Projet
