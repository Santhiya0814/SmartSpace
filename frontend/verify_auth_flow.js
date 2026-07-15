import axios from 'axios';

async function verifyAuthFlow() {
  console.log("=== Starting Auth Flow Verification ===");
  try {
    const randomSuffix = Math.floor(Math.random() * 10000);
    const email = `testuser_${randomSuffix}@example.com`;
    const password = 'Password123!';

    // 0. Register User
    console.log(`0. Registering new user: ${email}...`);
    await axios.post('http://localhost:5173/api/auth/register', {
      name: 'Test User',
      email: email,
      password: password,
      role: 'USER'
    }).catch(err => {
      // Ignore if user already exists or similar, but this is random so it should work
    });

    // 1. Perform Login
    console.log("\n1. Sending login request...");
    const loginResponse = await axios.post('http://localhost:5173/api/auth/login', {
      email: email,
      password: password
    });

    const token = loginResponse.data.data.token;
    if (!token) {
      throw new Error("Token was not returned in the login response.");
    }
    
    console.log("✅ Login successful.");
    console.log(`✅ JWT obtained: ${token.substring(0, 30)}...`);

    // Simulated localStorage
    const localStorage = {
      token: token
    };
    console.log("✅ JWT 'stored' in simulated localStorage.");

    // 2. Prepare Recommendation Request with Auth Header
    console.log("\n2. Preparing Recommendation API Request...");
    const payload = {
      plotArea: 1000,
      budget: 30,
      bhkType: '2BHK',
      familySize: 3,
      floors: 1,
      bathrooms: 2,
      kitchenPreference: 'MODERN',
      facingDirection: 'NORTH',
      hasParking: true,
      hasGarden: false,
      hasBalcony: false,
      futureExpansion: false,
      specialRequirements: ''
    };

    console.log(`✅ Authorization Header to be sent: Bearer ${localStorage.token.substring(0, 30)}...`);

    // 3. Hit the Protected Endpoint
    console.log("\n3. Hitting protected recommendation endpoint...");
    const reqResponse = await axios.post('http://localhost:5173/api/recommendation', payload, {
      headers: {
        'Authorization': `Bearer ${localStorage.token}`
      }
    });

    console.log(`✅ Recommendation Endpoint returned HTTP ${reqResponse.status}`);
    console.log("✅ Response payload summary:");
    console.log(`   Success: ${reqResponse.data.success}`);
    console.log(`   Recommendations count: ${reqResponse.data.data.length}`);

    console.log("\n=== Verification Completed Successfully ===");
  } catch (err) {
    console.error("\n❌ Verification Failed:");
    if (err.response) {
      console.error(`HTTP Status: ${err.response.status}`);
      console.error(`Response Data:`, err.response.data);
    } else {
      console.error(`Error Message: ${err.message}`);
    }
  }
}

verifyAuthFlow();
