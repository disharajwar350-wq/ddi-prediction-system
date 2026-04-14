# DDI Prediction System

An end-to-end full-stack AI-powered Drug-Drug Interaction (DDI) 
Severity Prediction System developed as part of the Advanced Java 
Programming & Web Technologies course (PAMCA603) at Vellore Institute 
of Technology, Chennai.

## Overview
This system predicts the severity of drug-drug interactions in real-time 
by combining a Java Spring Boot web application with a Python deep 
learning backend (Graph Neural Network).

## Tech Stack
- **Java:** Spring Boot 2.7.14, Hibernate/JPA, JDBC, Servlet Session Management
- **Python:** Flask, GNN Model, DrugBank Dataset (161,770 pairs)
- **Database:** MySQL
- **Architecture:** MVC (Model-View-Controller)

## Features
- Real-time DDI severity prediction
- Three-tier prediction engine (DB lookup → GNN → Rule-based fallback)
- Secure login with HttpSession management
- REST API integration between Java and Python via HttpURLConnection

## Project Structure
- `/java-backend` — Spring Boot MVC application (NetBeans)
- `/python-ml` — Flask API with trained GNN model (VS Code)

## Course
Advanced Java Programming & Web Technologies (PAMCA603)
Vellore Institute of Technology, Chennai — Winter Semester 2025–2026

## Author
Disha Rajwar | Reg No: 25MCA1076
Under the guidance of Dr. Jeya Mala, SCOPE
