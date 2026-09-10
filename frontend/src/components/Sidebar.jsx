import { NavLink } from "react-router-dom";
import BrandLogo from "./BrandLogo";
import "./Sidebar.css";


  const menuItems = [
  { label: "Dashboard", path: "/" },
  { label: "Analyse temporelle", path: "/temporelle" },
  { label: "Analyse du Réseau", path: "/reseau" },
  { label: "Produits", path: "/produits" },
  { label: "Comparaison", path: "/comparaison" },
  { label: "Rapports", path: "/rapports" },
  { label: "Détail PDV A (en cours)", path: "/detail-pdv-a" },
  { label: "Détail PDV A-1", path: "/detail-pdv-a-1" },

];

function Sidebar({ collapsed, onToggle }) {
  return (
    <aside className={`sidebar ${collapsed ? "collapsed" : ""}`}>
      <div className="sidebar-brand">
        <BrandLogo variant="sidebar" className="brand-logo-img--sidebar" />
        {!collapsed && (
          <div>
            <p className="brand-title">
              Damane<span className="accent">Cash</span>
            </p>
            <p className="brand-subtitle">Chiffre d'affaires</p>
          </div>
        )}
      </div>

      <nav className="sidebar-menu">
        {menuItems.map((item) => (
          <NavLink
            key={item.path}
            to={item.path}
            end={item.path === "/"}
            title={item.label}
            className={({ isActive }) =>
              isActive ? "menu-item active" : "menu-item"
            }
          >
            {collapsed ? item.label.charAt(0) : item.label}
          </NavLink>
        ))}
      </nav>

      <button className="sidebar-toggle" onClick={onToggle}>
        {collapsed ? "›" : "‹  Réduire"}
      </button>
    </aside>
  );
}

export default Sidebar;