<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>选规格 - ${drink.name}</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: "Microsoft YaHei", sans-serif; background: #fdf6f0;
               display: flex; justify-content: center; padding-top: 60px; }
        .box { background: #fff; padding: 36px 44px; border-radius: 12px; width: 400px;
               box-shadow: 0 4px 16px rgba(0,0,0,.08); }
        h2 { color: #b5651d; margin-bottom: 4px; }
        .price { color: #d2691e; font-size: 22px; font-weight: bold; margin-bottom: 20px; }
        label { display: block; font-size: 14px; color: #666; margin: 14px 0 6px; }
        .cups { display: flex; gap: 12px; }
        .cups label { margin: 0; flex: 1; border: 1px solid #ddd; border-radius: 6px;
                      padding: 10px; text-align: center; cursor: pointer; color: #333; }
        .cups input { margin-right: 6px; }
        select, input[type=number] { width: 100%; padding: 9px; border: 1px solid #ddd; border-radius: 6px; }
        button { margin-top: 24px; width: 100%; padding: 12px; background: #d2691e; color: #fff;
                 border: none; border-radius: 24px; cursor: pointer; font-size: 16px; }
        button:hover { background: #b5571a; }
        a { display: block; text-align: center; margin-top: 14px; color: #999; font-size: 13px; }
    </style>
</head>
<body>
<div class="box">
    <img src="${pageContext.request.contextPath}/${drink.image}" alt="${drink.name}"
         style="width: 180px; height: 180px; object-fit: cover; border-radius: 12px; display: block; margin: 0 auto 14px;">
    <h2 style="text-align: center;">${drink.name}</h2>
    <div class="price" style="text-align: center;">&yen;${drink.price} 起</div>
    <form action="cart_add.action" method="post">
        <input type="hidden" name="drinkId" value="${drink.id}">
        <label>杯型</label>
        <div class="cups">
            <label><input type="radio" name="cup" value="M" checked>中杯 &yen;${drink.price}</label>
            <label><input type="radio" name="cup" value="L">大杯 &yen;${drink.price + 3}</label>
        </div>
        <label>甜度</label>
        <select name="sweet">
            <option>正常糖</option>
            <option>七分糖</option>
            <option>三分糖</option>
            <option>无糖</option>
        </select>
        <label>冰量</label>
        <select name="ice">
            <option>正常冰</option>
            <option>少冰</option>
            <option>去冰</option>
            <option>热饮</option>
        </select>
        <label>数量</label>
        <input type="number" name="quantity" value="1" min="1" max="20">
        <button type="submit">加入购物车</button>
    </form>
    <a href="menu.action">&larr; 返回菜单</a>
</div>
</body>
</html>
