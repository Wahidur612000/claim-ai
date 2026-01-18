export interface ClaimRequest {
  patientName: string;
  policyNumber: string;
  amount: number;
  diagnosis: string;
  documentsProvided: boolean;
}

export interface ClaimResponse {
  id: string;
  status: string;
  decisionReason: string;
  confidenceScore: number;
}
