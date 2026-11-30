import { useEffect, useState } from 'react'

const NUMBER = 2 // 상품 번호

// 11_04: 화면은 CloudFront, API는 서버(DuckDNS) — 주소가 다르다. 빌드할 때 .env.production의 VITE_API_URL이 들어간다
//   값이 없으면(개발·11_02) 같은 주소로 부른다
const API = import.meta.env.VITE_API_URL ?? ''

export default function App() {
  const [product, setProduct] = useState(null)
  const [rating, setRating] = useState(null)
  const [reviews, setReviews] = useState([])
  const [msg, setMsg] = useState('')

  async function load() {
    setProduct(await (await fetch(`${API}/product?number=${NUMBER}`)).json())
    setRating(await (await fetch(`${API}/product/${NUMBER}/rating`)).json())
    setReviews((await (await fetch(`${API}/product/${NUMBER}/reviews`)).json()).content)
  }

  useEffect(() => { load() }, [])

  async function submit(e) {
    e.preventDefault()
    const f = new FormData(e.target)
    const res = await fetch(`${API}/product/${NUMBER}/reviews`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ author: f.get('author'), rating: Number(f.get('rating')), content: f.get('content') }),
    })
    const body = await res.json()
    setMsg(res.ok ? '등록했습니다' : `${res.status} ${body.detail}`)
    load()
  }

  return (
    <main style={{ fontFamily: 'sans-serif', maxWidth: 640, margin: '2rem auto' }}>
      <h1>{product ? `${product.name} (${product.price}원)` : '상품'}</h1>
      <p>{rating ? `리뷰 ${rating.count}개 · 평균 ${rating.average}` : '평점을 불러오는 중…'}</p>
      <ul>
        {/* React는 글자를 그대로 넣는다 → 입력에 <script>가 있어도 실행되지 않는다 (9장 XSS) */}
        {reviews.map((v) => <li key={v.id}>{v.author} ★{v.rating} {v.content}</li>)}
      </ul>
      <form onSubmit={submit}>
        <input name="author" placeholder="작성자" required />
        <input name="rating" type="number" min="1" max="5" defaultValue="5" required />
        <input name="content" placeholder="내용" required />
        <button>리뷰 쓰기</button>
      </form>
      <p>{msg}</p>
    </main>
  )
}
