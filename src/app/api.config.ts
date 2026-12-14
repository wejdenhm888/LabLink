import { environment } from '../environments/environment';

// adresse du backend Spring Boot, utilisée par tous les services
// (localhost avec ng serve, l'adresse du serveur avec ng build : voir src/environments)
export const API_URL = environment.apiUrl;
