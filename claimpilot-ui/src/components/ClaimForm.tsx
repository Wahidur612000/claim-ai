import { useState } from "react";
import { submitClaim, processClaim } from "../api/claimApi";
import type { ClaimRequest, ClaimResponse } from "../types/Claim";

const ClaimForm = () => {
  const [claim, setClaim] = useState<ClaimRequest>({
    patientName: "",
    policyNumber: "",
    amount: 0,
    diagnosis: "",
    documentsProvided: false,
  });

  const [result, setResult] = useState<ClaimResponse | null>(null);

  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const { name, value, type, checked } = e.target;

    setClaim((prev) => ({
      ...prev,
      [name]: type === "checkbox" ? checked : name === "amount" ? Number(value) : value,
    }));
  };

  const handleSubmit = async () => {
    try {
      const submitted = await submitClaim(claim);
      const processed = await processClaim(submitted.data.id);
      setResult(processed.data);
    } catch (error) {
      alert("Error processing claim");
    }
  };

  return (
    <div style={{ maxWidth: 500, margin: "auto" }}>
      <h2>ClaimPilot AI</h2>

      <input name="patientName" placeholder="Patient Name" onChange={handleChange} />
      <input name="policyNumber" placeholder="Policy Number" onChange={handleChange} />
      <input name="amount" type="number" placeholder="Claim Amount" onChange={handleChange} />
      <input name="diagnosis" placeholder="Diagnosis" onChange={handleChange} />

      <label>
        <input type="checkbox" name="documentsProvided" onChange={handleChange} />
        Documents Provided
      </label>

      <br />
      <button onClick={handleSubmit}>Process Claim</button>

      {result && (
        <div style={{ marginTop: 20 }}>
          <h3>Decision</h3>
          <p><b>Status:</b> {result.status}</p>
          <p><b>Reason:</b> {result.decisionReason}</p>
          <p><b>Confidence:</b> {result.confidenceScore}</p>
        </div>
      )}
    </div>
  );
};

export default ClaimForm;
