import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '@/contexts/AuthContext';
import { FiHome, FiMap, FiHeart, FiUser, FiLogOut, FiTag } from 'react-icons/fi';
import './Header.css';

export const Header: React.FC = () => {
  const { user, isAuthenticated, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = async () => {
    try {
      await logout();
      navigate('/login');
    } catch (error) {
      console.error('Erro ao fazer logout:', error);
    }
  };

  return (
    <header className="header">
      <div className="header-container">
        <Link to="/" className="logo">
          <FiMap className="logo-icon" />
          <span>Netflix Mercados</span>
        </Link>

        <nav className="nav">
          <Link to="/" className="nav-link">
            <FiHome /> Home
          </Link>
          <Link to="/mercados" className="nav-link">
            <FiMap /> Mercados
          </Link>
          <Link to="/promocoes" className="nav-link">
            <FiTag /> Promoções
          </Link>
          {isAuthenticated && (
            <Link to="/favoritos" className="nav-link">
              <FiHeart /> Favoritos
            </Link>
          )}
        </nav>

        <div className="user-menu">
          {isAuthenticated ? (
            <>
              <Link to="/perfil" className="user-link">
                <FiUser />
                <span>{user?.nome}</span>
              </Link>
              <button onClick={handleLogout} className="logout-btn">
                <FiLogOut />
                <span>Sair</span>
              </button>
            </>
          ) : (
            <>
              <Link to="/login" className="btn btn-outline">
                Entrar
              </Link>
              <Link to="/register" className="btn btn-primary">
                Cadastrar
              </Link>
            </>
          )}
        </div>
      </div>
    </header>
  );
};
