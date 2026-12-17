import { useEffect, useState } from "react";

const INITIAL_FORM={petName:"",ownerName:"",cageType:"SMALL",checkInDate:"2026-12-24",nights:2};
const formatVnd=(value)=>new Intl.NumberFormat("vi-VN").format(value||0)+" VND";

async function api(path,options={}){
  const response=await fetch(path,{...options,headers:{ "Content-Type":"application/json", ...(options.headers||{}) }});
  const text=await response.text();
  let data=null;
  try{data=text?JSON.parse(text):null}catch{throw new Error("Invalid server response");}
  if(!response.ok) throw new Error(data?.error||`HTTP ${response.status}`);
  return data;
}

export default function App(){
  const [today,setToday]=useState("...");
  const [stays,setStays]=useState([]);
  const [form,setForm]=useState(INITIAL_FORM);
  const [statusFilter,setStatusFilter]=useState("");
  const [petNameFilter,setPetNameFilter]=useState("");
  const [reportDate,setReportDate]=useState("2026-12-26");
  const [report,setReport]=useState(null);
  const [banner,setBanner]=useState(null);
  const [loading,setLoading]=useState(false);
  const [action,setAction]=useState(null);
  const [newDate,setNewDate]=useState("");
  const [loyaltyCode,setLoyaltyCode]=useState("");
  const [history,setHistory]=useState([]);

  async function load(){
    setLoading(true);
    try{
      const params=new URLSearchParams();
      if(petNameFilter.trim()) params.set("petName",petNameFilter.trim());
      if(statusFilter) params.set("status",statusFilter);
      setStays(await api("/api/stays"+(params.size?"?"+params:"")));
    }catch(error){setBanner({type:"err",text:error.message});}finally{setLoading(false);}
  }
  useEffect(()=>{api("/api/health").then(d=>setToday(d.today||"2026-12-20")).catch(e=>setBanner({type:"err",text:e.message}));load();},[]);

  async function createStay(event){
    event.preventDefault(); setLoading(true);
    try{
      await api("/api/stays",{method:"POST",body:JSON.stringify({...form,nights:Number(form.nights)})});
      setBanner({type:"ok",text:"Tạo đơn thành công"}); setForm(INITIAL_FORM); await load();
    }catch(error){setBanner({type:"err",text:error.message});}finally{setLoading(false);}
  }
  async function cancelStay(stay){
    if(!window.confirm(`Hủy đơn #${stay.id}?`)) return;
    try{await api(`/api/stays/${stay.id}/cancel`,{method:"PATCH"});setBanner({type:"ok",text:"Đã hủy đơn"});await load();}
    catch(error){setBanner({type:"err",text:error.message});}
  }
  async function reschedule(){
    try{
      const data=await api(`/api/stays/${action.stay.id}/reschedule`,{method:"PATCH",body:JSON.stringify({newCheckInDate:newDate})});
      setBanner({type:"ok",text:`Đổi lịch thành công. Phí thực tế: ${formatVnd(data.fee)}`});
      setAction(null); await load();
    }catch(error){setBanner({type:"err",text:error.message});}
  }
  async function openHistory(stay){
    try{setHistory(await api(`/api/stays/${stay.id}/reschedule-history`));setAction({type:"history",stay});}
    catch(error){setBanner({type:"err",text:error.message});}
  }
  async function complete(){
    try{
      await api(`/api/stays/${action.stay.id}/complete`,{method:"PATCH",body:JSON.stringify({loyaltyCode:loyaltyCode.trim()||null})});
      setBanner({type:"ok",text:"Hoàn tất đơn thành công"});setAction(null);setLoyaltyCode("");await load();
    }catch(error){setBanner({type:"err",text:error.message});}
  }
  async function viewReport(){
    try{setReport(await api(`/api/reports/daily?date=${encodeURIComponent(reportDate)}`));setBanner(null);}
    catch(error){setBanner({type:"err",text:error.message});setReport(null);}
  }
  const previewPrice=(form.cageType==="SMALL"?200000:250000)*Number(form.nights||0);
  const previewRescheduleFee=()=>{
    if(action?.type!=="reschedule"||today==="..."||!action.stay.checkInDate) return 0;
    const oldDate=new Date(action.stay.checkInDate+"T00:00:00Z");
    const systemDate=new Date(today+"T00:00:00Z");
    const noticeDays=Math.round((oldDate-systemDate)/86400000);
    if(noticeDays>=3) return 0;
    if(noticeDays>=1) return Math.round(action.stay.totalPrice*0.15);
    if(noticeDays===0) return Math.round(action.stay.totalPrice*0.30);
    return 0;
  };

  return <div>
    <h1>PawCare - Quản lý lịch lưu trú thú cưng</h1>
    <div className="meta">Ngày hệ thống (TODAY): {today}</div>
    {banner&&<div className={`banner ${banner.type}`}>{banner.text}</div>}
    <div className="card"><h3>Tạo đơn lưu trú mới</h3>
      <form className="form-grid" onSubmit={createStay}>
        <input placeholder="Tên thú cưng" value={form.petName} onChange={e=>setForm({...form,petName:e.target.value})} required/>
        <input placeholder="Tên chủ nuôi" value={form.ownerName} onChange={e=>setForm({...form,ownerName:e.target.value})} required/>
        <select value={form.cageType} onChange={e=>setForm({...form,cageType:e.target.value})}><option value="SMALL">Chuồng SMALL (200.000/đêm)</option><option value="LARGE">Chuồng LARGE (250.000/đêm)</option></select>
        <input type="date" value={form.checkInDate} onChange={e=>setForm({...form,checkInDate:e.target.value})} required/>
        <input type="number" min="1" max="30" value={form.nights} onChange={e=>setForm({...form,nights:e.target.value})} required/>
        <div>Giá dự kiến: <strong>{formatVnd(previewPrice)}</strong></div>
        <button type="submit" disabled={loading}>Đặt lịch</button>
      </form>
    </div>
    <div className="card"><h3>Danh sách đơn lưu trú</h3>
      <div className="filter-row">
        <input placeholder="Tìm theo tên thú cưng..." value={petNameFilter} onChange={e=>setPetNameFilter(e.target.value)}/>
        <select value={statusFilter} onChange={e=>setStatusFilter(e.target.value)}><option value="">Tất cả trạng thái</option><option>BOOKED</option><option>CANCELLED</option><option>COMPLETED</option></select>
        <button type="button" onClick={load} disabled={loading}>Lọc</button>
      </div>
      {loading?<div>Đang tải...</div>:<table><thead><tr><th>ID</th><th>Thú cưng</th><th>Chủ nuôi</th><th>Chuồng</th><th>Ngày nhận</th><th>Đêm</th><th>Tổng tiền</th><th>Phí đổi</th><th>Lần đổi</th><th>Trạng thái</th><th>Thao tác</th></tr></thead><tbody>
        {stays.length===0?<tr><td colSpan="11">Không có đơn phù hợp.</td></tr>:stays.map(s=><tr key={s.id}><td>{s.id}</td><td>{s.petName}</td><td>{s.ownerName}</td><td>{s.kennelType}</td><td>{s.checkInDate}</td><td>{s.nights}</td><td>{formatVnd(s.totalPrice)}</td><td>{formatVnd(s.totalFee)}</td><td>{s.rescheduleCount}</td><td>{s.status}</td><td>
          {s.status==="BOOKED"&&<><button className="secondary" onClick={()=>{setNewDate("");setAction({type:"reschedule",stay:s});}}>Đổi lịch</button><button onClick={()=>cancelStay(s)}>Hủy</button><button className="secondary" onClick={()=>{setLoyaltyCode("");setAction({type:"complete",stay:s});}}>Hoàn tất</button></>}
          <button className="secondary" onClick={()=>openHistory(s)}>Lịch sử</button>
        </td></tr>)}
      </tbody></table>}
    </div>
    {action&&<div className="modal-backdrop"><div className="modal"><h3>{action.type==="reschedule"?"Đổi lịch":action.type==="complete"?"Hoàn tất đơn":"Lịch sử đổi lịch"} #{action.stay.id}</h3>
      {action.type==="reschedule"&&<><p>Ngày cũ: {action.stay.checkInDate} | Đã đổi: {action.stay.rescheduleCount}/2</p><p>Phí dự kiến: {formatVnd(previewRescheduleFee())}</p><input type="date" value={newDate} onChange={e=>setNewDate(e.target.value)} /><button onClick={reschedule}>Xác nhận đổi lịch</button></>}
      {action.type==="complete"&&<><p>Tổng tiền lưu trú: {formatVnd(action.stay.totalPrice)}</p><p>Tổng phí đổi lịch: {formatVnd(action.stay.totalFee)}</p><input placeholder="Mã loyalty (PAW10)" value={loyaltyCode} onChange={e=>setLoyaltyCode(e.target.value)} /><p>Thành tiền: {formatVnd(action.stay.totalPrice+action.stay.totalFee-(loyaltyCode.trim().toUpperCase()==="PAW10"&&action.stay.nights>=2?Math.min(Math.round(action.stay.totalPrice*0.1),100000):0))}</p><button onClick={complete}>Xác nhận hoàn tất</button></>}
      {action.type==="history"&&<>{history.length===0?<p>Chưa có lịch sử đổi lịch.</p>:<table><thead><tr><th>Cũ</th><th>Mới</th><th>Báo trước</th><th>Phí</th><th>Ngày thực hiện</th></tr></thead><tbody>{history.map((h,i)=><tr key={i}><td>{h.oldCheckInDate}</td><td>{h.newCheckInDate}</td><td>{h.noticeDays}</td><td>{formatVnd(h.fee)}</td><td>{h.rescheduledAt}</td></tr>)}</tbody></table>}</>}
      <button className="secondary" onClick={()=>setAction(null)}>Đóng</button>
    </div></div>}
    <div className="card"><h3>Báo cáo công suất và doanh thu theo ngày</h3><div className="filter-row"><input type="date" value={reportDate} onChange={e=>setReportDate(e.target.value)}/><button type="button" onClick={viewReport}>Xem báo cáo</button></div>
      {report&&<div className="report"><p><strong>SMALL:</strong> {report.occupancy.SMALL.used}/4 đã dùng, {report.occupancy.SMALL.available} còn trống</p><p><strong>LARGE:</strong> {report.occupancy.LARGE.used}/4 đã dùng, {report.occupancy.LARGE.available} còn trống</p><p>Đơn hoàn tất: {report.revenue.completedCount}</p><p>Doanh thu gốc: {formatVnd(report.revenue.grossRevenue)}</p><p>Tổng phí đổi lịch: {formatVnd(report.revenue.totalRescheduleFee)}</p><p>Tổng giảm giá: {formatVnd(report.revenue.totalDiscount)}</p><p>Doanh thu thực thu: {formatVnd(report.revenue.netRevenue)}</p></div>}
    </div>
  </div>;
}
