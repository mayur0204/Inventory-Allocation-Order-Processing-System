import React from 'react';
import CreateOrder from './CreateOrder';

function App() {
  return (
    <div className="App">
      <header style={{ padding: '20px', backgroundColor: '#282c34', color: 'white', textAlign: 'center' }}>
        <h1>Intern Inventory System</h1>
      </header>
      <main>
        <CreateOrder />
      </main>
    </div>
  );
}
export default App;
