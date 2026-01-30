import React, { ReactNode } from 'react';
import { Header } from './Header';
import './Layout.css';

interface LayoutProps {
  children: ReactNode;
}

export const Layout: React.FC<LayoutProps> = ({ children }) => {
  return (
    <div className="layout">
      <Header />
      <main className="main-content">{children}</main>
      <footer className="footer">
        <div className="footer-content">
          <p>&copy; 2026 Netflix Mercados. Todos os direitos reservados.</p>
          <div className="footer-links">
            <a href="/sobre">Sobre</a>
            <a href="/contato">Contato</a>
            <a href="/termos">Termos de Uso</a>
            <a href="/privacidade">Privacidade</a>
          </div>
        </div>
      </footer>
    </div>
  );
};
