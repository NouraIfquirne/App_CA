import { useState } from "react";
import { BrowserRouter, Routes, Route, Outlet } from "react-router-dom";
import Sidebar from "./components/Sidebar";
import RouteProtegee from "./components/RouteProtegee";
import RoutePublique from "./components/RoutePublique";
import Login from "./pages/Login";
import Dashboard from "./pages/Dashboard";
import AnalyseTemporelle from "./pages/AnalyseTemporelle";
import AnalyseGeographique from "./pages/AnalyseGeographique";
import Produits from "./pages/Produits";
import Comparaison from "./pages/Comparaison";
import "./App.css";

import UserProfile from "./components/UserProfile";
import { FiltresProvider } from "./context/FiltresContext";
import { CacheProvider } from "./context/CacheContext";
import Rapports from "./pages/Rapports";
import DetailPdvA from "./pages/DetailPdvA";
import DetailPdvAMoins1 from "./pages/DetailPdvAMoins1";

function LayoutAvecSidebar({ collapsed, onToggle }) {
  return (
    <div className={`app-layout ${collapsed ? "sidebar-collapsed" : ""}`}>
      <Sidebar collapsed={collapsed} onToggle={onToggle} />
      <main className="main-content">
        <div className="app-topbar">
          <UserProfile />
        </div>
        <Outlet />
      </main>
    </div>
  );
}

function App() {
  const [collapsed, setCollapsed] = useState(false);

  return (
    <BrowserRouter>
      <FiltresProvider>
        <CacheProvider>
          <Routes>
            <Route path="/login" element={<RoutePublique><Login /></RoutePublique>} />

            <Route
              element={
                <RouteProtegee>
                  <LayoutAvecSidebar
                    collapsed={collapsed}
                    onToggle={() => setCollapsed(!collapsed)}
                  />
                </RouteProtegee>
              }
            >
              <Route path="/" element={<Dashboard />} />
              <Route path="/temporelle" element={<AnalyseTemporelle />} />
              <Route path="/reseau" element={<AnalyseGeographique />} />
              <Route path="/produits" element={<Produits />} />
              <Route path="/comparaison" element={<Comparaison />} />
              <Route path="/rapports" element={<Rapports />} />
              <Route path="/detail-pdv-a" element={<DetailPdvA />} />
              <Route path="/detail-pdv-a-1" element={<DetailPdvAMoins1 />} />
            </Route>
          </Routes>
        </CacheProvider>
      </FiltresProvider>
    </BrowserRouter>
  );
}

export default App;
