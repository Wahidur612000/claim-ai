import axios from "axios";
import type { ClaimRequest, ClaimResponse } from "../types/Claim";

const API_BASE = "http://localhost:8080";

export const submitClaim = (claim: ClaimRequest) =>
  axios.post<ClaimResponse>(`${API_BASE}/claims`, claim);

export const processClaim = (id: string) =>
  axios.post<ClaimResponse>(`${API_BASE}/claims/${id}/process`);

export const getClaim = (id: string) =>
  axios.get<ClaimResponse>(`${API_BASE}/claims/${id}`);
