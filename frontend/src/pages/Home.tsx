import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { mercadoService } from '@/services/mercado.service';
import { promocaoService } from '@/services/promocao.service';
import { Mercado, Promocao } from '@/types';
import { Loading } from '@/components/common/Loading';
import { FiMap, FiMapPin, FiTag, FiArrowRight } from 'react-icons/fi';
import './Home.css';

export const Home: React.FC = () => {
  const [mercados, setMercados] = useState<Mercado[]>([]);
  const [promocoes, setPromocoes] = useState<Promocao[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    try {
      const [mercadosResponse, promocoesData] = await Promise.all([
        mercadoService.listar({ size: 6 }),
        promocaoService.listarAtivas(),
      ]);
      setMercados(mercadosResponse.content);
      setPromocoes(promocoesData.slice(0, 4));
    } catch (error) {
      console.error('Erro ao carregar dados:', error);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return <Loading />;
  }

  return (
    <div className="home">
      <section className="hero">
        <div className="hero-content">
          <h1>Encontre os melhores mercados perto de você</h1>
          <p>
            Descubra mercados, compare preços e aproveite promoções exclusivas na
            sua região
          </p>
          <div className="hero-actions">
            <Link to="/mercados" className="btn btn-large btn-primary">
              <FiMap /> Explorar Mercados
            </Link>
            <Link to="/promocoes" className="btn btn-large btn-outline">
              <FiTag /> Ver Promoções
            </Link>
          </div>
        </div>
      </section>

      <section className="features">
        <div className="container">
          <div className="features-grid">
            <div className="feature-card">
              <div className="feature-icon">
                <FiMapPin />
              </div>
              <h3>Localização Inteligente</h3>
              <p>Encontre mercados próximos a você com geolocalização precisa</p>
            </div>
            <div className="feature-card">
              <div className="feature-icon">
                <FiTag />
              </div>
              <h3>Promoções Exclusivas</h3>
              <p>Aproveite ofertas e descontos especiais dos parceiros</p>
            </div>
            <div className="feature-card">
              <div className="feature-icon">
                <FiMap />
              </div>
              <h3>Avaliações Reais</h3>
              <p>Veja opiniões de outros clientes antes de visitar</p>
            </div>
          </div>
        </div>
      </section>

      {mercados.length > 0 && (
        <section className="section">
          <div className="container">
            <div className="section-header">
              <h2>Mercados em Destaque</h2>
              <Link to="/mercados" className="see-all">
                Ver todos <FiArrowRight />
              </Link>
            </div>
            <div className="mercados-grid">
              {mercados.map((mercado) => (
                <Link
                  key={mercado.id}
                  to={`/mercados/${mercado.id}`}
                  className="mercado-card"
                >
                  <div className="mercado-info">
                    <h3>{mercado.nome}</h3>
                    <p className="endereco">
                      <FiMapPin /> {mercado.bairro}, {mercado.cidade}
                    </p>
                    {mercado.avaliacaoMedia && (
                      <div className="rating">
                        ⭐ {mercado.avaliacaoMedia.toFixed(1)} ({mercado.totalAvaliacoes}{' '}
                        avaliações)
                      </div>
                    )}
                  </div>
                </Link>
              ))}
            </div>
          </div>
        </section>
      )}

      {promocoes.length > 0 && (
        <section className="section section-promocoes">
          <div className="container">
            <div className="section-header">
              <h2>Promoções Ativas</h2>
              <Link to="/promocoes" className="see-all">
                Ver todas <FiArrowRight />
              </Link>
            </div>
            <div className="promocoes-grid">
              {promocoes.map((promocao) => (
                <div key={promocao.id} className="promocao-card">
                  <div className="promocao-header">
                    <FiTag className="promocao-icon" />
                    {promocao.desconto && (
                      <span className="desconto">{promocao.desconto}% OFF</span>
                    )}
                  </div>
                  <h3>{promocao.titulo}</h3>
                  <p className="mercado-nome">{promocao.mercadoNome}</p>
                  <p className="descricao">{promocao.descricao}</p>
                </div>
              ))}
            </div>
          </div>
        </section>
      )}
    </div>
  );
};
