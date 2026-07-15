const axios = require('axios');

async function test() {
  try {
    const token = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiI2YTRjZTE2ZmI1ZTI4ODFlZWMwNDAxMzkiLCJlbWFpbCI6ImF0bGFzX3Rlc3RAZXhhbXBsZS5jb20iLCJyb2xlIjoiVVNFUiIsImlzcyI6IlNtYXJ0U3BhY2UgQUkiLCJpYXQiOjE3ODM0ODY0NTMsImV4cCI6MTc4MzU3Mjg1M30.r7MUfJEAyoS_bUuC-eyasT_mSnmqcaTqQTcEpw0o-LI";
    const payload = {
      plotArea: 1500,
      budget: 60,
      bhkType: '2BHK',
      familySize: 4,
      floors: 1,
      kitchenPreference: 'MODERN',
      facingDirection: 'NORTH',
      hasParking: true,
      hasGarden: false,
      hasBalcony: false,
      futureExpansion: false,
      specialRequirements: '',
      bathrooms: 2
    };

    console.log("Sending payload:", payload);

    const response = await axios.post('http://localhost:5173/api/recommendation', payload, {
      headers: {
        'Authorization': `Bearer ${token}`
      }
    });

    console.log("Success:", response.data);
  } catch (err) {
    if (err.response) {
      console.log("Error Status:", err.response.status);
      console.log("Error Data:", err.response.data);
    } else {
      console.log("Error:", err.message);
    }
  }
}

test();
