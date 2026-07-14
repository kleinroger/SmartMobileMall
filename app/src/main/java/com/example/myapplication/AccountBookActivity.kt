package com.example.myapplication

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class AccountBookActivity : AppCompatActivity() {

    private lateinit var lvTransactions: ListView
    private lateinit var tvTotalIncome: TextView
   private lateinit var tvTotalExpense: TextView
   private lateinit var tvBalance: TextView
  private lateinit var adapter: TransactionAdapter
   private lateinit var layoutEmptyState: LinearLayout
    private lateinit var tvStartDate: TextView
    private lateinit var tvEndDate: TextView
    private lateinit var btnQuick7Days: Button
    private lateinit var btnQuickThisMonth: Button
    private lateinit var btnQuickLastMonth: Button
    private var startTimeMillis: Long = 0L
    private var endTimeMillis: Long = 0L

   override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_account_book)

        TransactionManager.init(this)

        val ivBack = findViewById<ImageView>(R.id.ivBack)
        val btnAddTransaction = findViewById<Button>(R.id.btnAddTransaction)
        lvTransactions = findViewById(R.id.lvTransactions)
        tvTotalIncome = findViewById(R.id.tvTotalIncome)
       tvTotalExpense = findViewById(R.id.tvTotalExpense)
       tvBalance = findViewById(R.id.tvBalance)
       layoutEmptyState = findViewById(R.id.layoutEmptyState)
        tvStartDate = findViewById(R.id.tvStartDate)
        tvEndDate = findViewById(R.id.tvEndDate)
        btnQuick7Days = findViewById(R.id.btnQuick7Days)
        btnQuickThisMonth = findViewById(R.id.btnQuickThisMonth)
        btnQuickLastMonth = findViewById(R.id.btnQuickLastMonth)

        // 默认本月
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        startTimeMillis = cal.timeInMillis
        endTimeMillis = System.currentTimeMillis()
        updateDateDisplay()

        tvStartDate.setOnClickListener { showDatePickerDialog(true) }
        tvEndDate.setOnClickListener { showDatePickerDialog(false) }

        btnQuick7Days.setOnClickListener {
            val c = Calendar.getInstance()
            c.add(Calendar.DAY_OF_YEAR, -7)
            c.set(Calendar.HOUR_OF_DAY, 0)
            c.set(Calendar.MINUTE, 0)
            c.set(Calendar.SECOND, 0)
            c.set(Calendar.MILLISECOND, 0)
            startTimeMillis = c.timeInMillis
            endTimeMillis = System.currentTimeMillis()
            updateDateDisplay()
            updateUI()
        }

        btnQuickThisMonth.setOnClickListener {
            val c = Calendar.getInstance()
            c.set(Calendar.DAY_OF_MONTH, 1)
            c.set(Calendar.HOUR_OF_DAY, 0)
            c.set(Calendar.MINUTE, 0)
            c.set(Calendar.SECOND, 0)
            c.set(Calendar.MILLISECOND, 0)
            startTimeMillis = c.timeInMillis
            endTimeMillis = System.currentTimeMillis()
            updateDateDisplay()
            updateUI()
        }

        btnQuickLastMonth.setOnClickListener {
            val c = Calendar.getInstance()
            c.add(Calendar.MONTH, -1)
            c.set(Calendar.DAY_OF_MONTH, 1)
            c.set(Calendar.HOUR_OF_DAY, 0)
            c.set(Calendar.MINUTE, 0)
            c.set(Calendar.SECOND, 0)
            c.set(Calendar.MILLISECOND, 0)
            startTimeMillis = c.timeInMillis
            c.set(Calendar.DAY_OF_MONTH, c.getActualMaximum(Calendar.DAY_OF_MONTH))
            c.set(Calendar.HOUR_OF_DAY, 23)
            c.set(Calendar.MINUTE, 59)
            c.set(Calendar.SECOND, 59)
            endTimeMillis = c.timeInMillis
            updateDateDisplay()
            updateUI()
        }

      // 返回按钮
      ivBack.setOnClickListener {
          finish()
      }

       // 添加记账按钮
       btnAddTransaction.setOnClickListener {
           showAddTransactionDialog()
       }

       // 长按删除
        // 点击查看详情
        lvTransactions.setOnItemClickListener { _, _, position, _ ->
            val transaction = adapter.getItem(position) as Transaction
            showTransactionDetailDialog(transaction)
        }

        // 长按删除
        lvTransactions.setOnItemLongClickListener { _, _, position, _ ->
           val transaction = adapter.getItem(position) as Transaction
           showDeleteConfirmDialog(transaction)
            true
       }

       updateUI()
    }

    override fun onResume() {
        super.onResume()
        updateUI()
    }

   private fun updateUI() {
        val allTransactions = TransactionManager.getTransactions()
        val transactions = allTransactions.filter {
            it.timestamp >= startTimeMillis && it.timestamp <= endTimeMillis
        }
        adapter = TransactionAdapter(transactions)
       lvTransactions.adapter = adapter

        // 切换空状态显示
        if (transactions.isEmpty()) {
            lvTransactions.visibility = View.GONE
            layoutEmptyState.visibility = View.VISIBLE
        } else {
            lvTransactions.visibility = View.VISIBLE
            layoutEmptyState.visibility = View.GONE
        }

        val income = transactions.filter { it.type == "income" }.sumOf { it.amount }
        val expense = transactions.filter { it.type == "expense" }.sumOf { it.amount }
       tvTotalIncome.text = String.format("¥%.2f", income)
       tvTotalExpense.text = String.format("¥%.2f", expense)
       tvBalance.text = String.format("¥%.2f", income - expense)
    }

    private fun showAddTransactionDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_transaction, null)
        val rgType = dialogView.findViewById<RadioGroup>(R.id.rgType)
        val rbExpense = dialogView.findViewById<RadioButton>(R.id.rbExpense)
        val rbIncome = dialogView.findViewById<RadioButton>(R.id.rbIncome)
        val etCategory = dialogView.findViewById<EditText>(R.id.etCategory)
        val etAmount = dialogView.findViewById<EditText>(R.id.etAmount)
        val etDescription = dialogView.findViewById<EditText>(R.id.etDescription)
        val btnCancel = dialogView.findViewById<Button>(R.id.btnCancel)
        val btnSave = dialogView.findViewById<Button>(R.id.btnSave)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        btnSave.setOnClickListener {
            val type = if (rgType.checkedRadioButtonId == R.id.rbIncome) "income" else "expense"
            val category = etCategory.text.toString().trim()
            val amountStr = etAmount.text.toString().trim()
            val description = etDescription.text.toString().trim()

            if (category.isEmpty()) {
                Toast.makeText(this, "请输入类别", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (amountStr.isEmpty()) {
                Toast.makeText(this, "请输入金额", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val amount = try {
                amountStr.toDouble()
            } catch (e: NumberFormatException) {
                Toast.makeText(this, "金额格式不正确", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            TransactionManager.addTransaction(type, category, amount, description)
            Toast.makeText(this, "记账成功", Toast.LENGTH_SHORT).show()
            updateUI()
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun showDeleteConfirmDialog(transaction: Transaction) {
        AlertDialog.Builder(this)
            .setTitle("删除记账")
            .setMessage("确定要删除这条记账记录吗？")
            .setPositiveButton("删除") { _, _ ->
                TransactionManager.deleteTransaction(transaction.id)
                updateUI()
                Toast.makeText(this, "已删除", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("取消", null)
           .show()
   }

    private fun showTransactionDetailDialog(transaction: Transaction) {
        val typeText = if (transaction.type == "income") "收入" else "支出"
        val autoText = if (transaction.isAuto) "（自动记账）" else "（手动记账）"
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val dateText = sdf.format(Date(transaction.timestamp))

        val message = """
类别：${transaction.category}
类型：$typeText
金额：¥${"%.2f".format(transaction.amount)}
日期：$dateText
描述：${transaction.description}
来源：$autoText
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("记账详情")
            .setMessage(message)
            .setPositiveButton("确定", null)
            .setNegativeButton("删除") { _, _ ->
                showDeleteConfirmDialog(transaction)
            }
           .show()
   }

    private fun showDatePickerDialog(isStart: Boolean) {
        val cal = Calendar.getInstance()
        if (isStart && startTimeMillis > 0) {
            cal.timeInMillis = startTimeMillis
        } else if (!isStart && endTimeMillis > 0) {
            cal.timeInMillis = endTimeMillis
        }
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH)
        val day = cal.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(this, { _, y, m, d ->
            val c = Calendar.getInstance()
            c.set(y, m, d, 0, 0, 0)
            c.set(Calendar.MILLISECOND, 0)
            if (isStart) {
                startTimeMillis = c.timeInMillis
            } else {
                c.set(Calendar.HOUR_OF_DAY, 23)
                c.set(Calendar.MINUTE, 59)
                c.set(Calendar.SECOND, 59)
                endTimeMillis = c.timeInMillis
            }
            updateDateDisplay()
            updateUI()
        }, year, month, day).show()
    }

    private fun updateDateDisplay() {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        tvStartDate.text = sdf.format(Date(startTimeMillis))
        tvEndDate.text = sdf.format(Date(endTimeMillis))
    }

  inner class TransactionAdapter(private val transactions: List<Transaction>) : BaseAdapter() {

        override fun getCount(): Int = transactions.size

        override fun getItem(position: Int): Any = transactions[position]

        override fun getItemId(position: Int): Long = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val view = convertView ?: LayoutInflater.from(this@AccountBookActivity)
                .inflate(R.layout.item_transaction, parent, false)

            val transaction = transactions[position]

            val viewTransactionIcon = view.findViewById<View>(R.id.viewTransactionIcon)
            val tvTransactionCategory = view.findViewById<TextView>(R.id.tvTransactionCategory)
            val tvTransactionDescription = view.findViewById<TextView>(R.id.tvTransactionDescription)
            val tvTransactionDate = view.findViewById<TextView>(R.id.tvTransactionDate)
            val tvTransactionAmount = view.findViewById<TextView>(R.id.tvTransactionAmount)
            val tvTransactionAuto = view.findViewById<TextView>(R.id.tvTransactionAuto)

            // 设置颜色
            val color = if (transaction.type == "income") {
                ContextCompat.getColor(this@AccountBookActivity, R.color.purple_500)
            } else {
                ContextCompat.getColor(this@AccountBookActivity, R.color.teal_200)
            }
            viewTransactionIcon.setBackgroundColor(color)
            tvTransactionAmount.setTextColor(if (transaction.type == "income") 
                ContextCompat.getColor(this@AccountBookActivity, R.color.purple_500) 
            else 
                ContextCompat.getColor(this@AccountBookActivity, R.color.teal_200))

            tvTransactionCategory.text = transaction.category
            tvTransactionDescription.text = transaction.description
            tvTransactionDate.text = formatTimestamp(transaction.timestamp)
            
            val amountText = if (transaction.type == "income") {
                "+¥%.2f".format(transaction.amount)
            } else {
                "-¥%.2f".format(transaction.amount)
            }
            tvTransactionAmount.text = amountText

            if (transaction.isAuto) {
                tvTransactionAuto.visibility = View.VISIBLE
            } else {
                tvTransactionAuto.visibility = View.GONE
            }

            return view
        }

        private fun formatTimestamp(timestamp: Long): String {
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            return sdf.format(Date(timestamp))
        }
    }
}
