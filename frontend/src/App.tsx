import { Routes, Route } from 'react-router-dom';
import { DefaultLayout } from './components/layout/DefaultLayout';
import LongTermPage from './pages/LongTermPage';
import ShortTermPage from './pages/ShortTermPage';
import { useTime } from './hooks/useTime';
import { useSSE } from './hooks/useSSE';

function App() {
  useTime();
  useSSE('/api/short/sse');

  return (
    <>
      <Routes>
        {/* 부모 레이아웃: 항상 보임 */}
        <Route path="/" element={<DefaultLayout />}>
          {/* index 라우트: '/' 경로로 접속 시 자동으로 short-term을 보여줌 */}
          <Route index element={<ShortTermPage />} />

          {/* 명시적 경로 */}
          <Route path="short-term" element={<ShortTermPage />} />
          <Route path="long-term" element={<LongTermPage />} />
        </Route>
      </Routes>
    </>
  );
}

export default App;
